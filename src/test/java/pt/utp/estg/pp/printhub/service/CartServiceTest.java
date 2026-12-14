package pt.utp.estg.pp.printhub.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import pt.utp.estg.pp.printhub.dto.AddCartItemRequest;
import pt.utp.estg.pp.printhub.dto.CartResponse;
import pt.utp.estg.pp.printhub.dto.UpdateCartItemRequest;
import pt.utp.estg.pp.printhub.entity.CartItem;
import pt.utp.estg.pp.printhub.entity.Color;
import pt.utp.estg.pp.printhub.entity.Material;
import pt.utp.estg.pp.printhub.entity.Product;
import pt.utp.estg.pp.printhub.entity.User;
import pt.utp.estg.pp.printhub.repository.CartItemRepository;
import pt.utp.estg.pp.printhub.repository.ColorRepository;
import pt.utp.estg.pp.printhub.repository.MaterialRepository;
import pt.utp.estg.pp.printhub.repository.ProductRepository;
import pt.utp.estg.pp.printhub.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários de {@link CartService} (JUnit 5 + Mockito).
 * <p>
 * Os repositórios são substituídos por mocks, por isso os testes não precisam de base de dados.
 * Cobrem o cálculo de totais, a soma de quantidades, o limite de 10 unidades, a validação
 * da cor/material, produtos inativos e o acesso ao carrinho de outro cliente.
 */
@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    private static final Integer USER_ID = 5;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private ColorRepository colorRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    // ---------- dados de teste ----------

    private Product product(Integer id, String price) {
        Product p = new Product();
        p.setId(id);
        p.setName("Vaso Geométrico");
        p.setBasePrice(new BigDecimal(price));
        p.setActive(true);
        return p;
    }

    private Material material(Integer id) {
        Material m = new Material();
        m.setId(id);
        m.setName("PLA");
        m.setActive(true);
        return m;
    }

    private Color color(Integer id, Material material) {
        Color c = new Color();
        c.setId(id);
        c.setName("Branco");
        c.setAvailable(true);
        c.setMaterial(material);
        return c;
    }

    private CartItem cartItem(Product product, Material material, Color color, int quantity) {
        CartItem item = new CartItem();
        item.setProduct(product);
        item.setMaterial(material);
        item.setColor(color);
        item.setQuantity(quantity);
        return item;
    }

    // Prepara os três "findById" (produto, material e cor) que o addItem usa
    private void stubCatalogo(Product product, Material material, Color color) {
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(materialRepository.findById(material.getId())).thenReturn(Optional.of(material));
        when(colorRepository.findById(color.getId())).thenReturn(Optional.of(color));
    }

    // ---------- getCart ----------

    @Test
    @DisplayName("getCart calcula o subtotal de cada item e o total do carrinho")
    void getCart_calculaTotais() {
        Material pla = material(1);
        Color branco = color(1, pla);
        CartItem vaso = cartItem(product(1, "12.99"), pla, branco, 2);   // 25.98
        CartItem suporte = cartItem(product(2, "5.00"), pla, branco, 1); //  5.00

        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of(vaso, suporte));

        CartResponse cart = cartService.getCart(USER_ID);

        assertEquals(2, cart.items().size());
        assertEquals(0, new BigDecimal("25.98").compareTo(cart.items().get(0).subtotal()));
        assertEquals(0, new BigDecimal("30.98").compareTo(cart.total()));
    }

    // ---------- addItem ----------

    @Test
    @DisplayName("addItem cria um item novo com a quantidade pedida")
    void addItem_novoItem_guardaQuantidade() {
        Product vaso = product(1, "12.99");
        Material pla = material(1);
        Color branco = color(1, pla);
        stubCatalogo(vaso, pla, branco);
        when(cartItemRepository.findByUserIdAndProductIdAndMaterialIdAndColorId(USER_ID, 1, 1, 1))
                .thenReturn(Optional.empty());
        when(userRepository.getReferenceById(USER_ID)).thenReturn(new User());
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of());

        cartService.addItem(USER_ID, new AddCartItemRequest(1, 1, 1, 2));

        ArgumentCaptor<CartItem> saved = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository).save(saved.capture());
        assertEquals(2, saved.getValue().getQuantity());
        assertSame(vaso, saved.getValue().getProduct());
    }

    @Test
    @DisplayName("addItem soma a quantidade quando o produto já está no carrinho com o mesmo material e cor")
    void addItem_itemExistente_somaQuantidade() {
        Product vaso = product(1, "12.99");
        Material pla = material(1);
        Color branco = color(1, pla);
        CartItem existente = cartItem(vaso, pla, branco, 3);
        stubCatalogo(vaso, pla, branco);
        when(cartItemRepository.findByUserIdAndProductIdAndMaterialIdAndColorId(USER_ID, 1, 1, 1))
                .thenReturn(Optional.of(existente));
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of(existente));

        cartService.addItem(USER_ID, new AddCartItemRequest(1, 1, 1, 2));

        assertEquals(5, existente.getQuantity());
        verify(cartItemRepository).save(existente);
    }

    @Test
    @DisplayName("addItem recusa com 400 quando se ultrapassam 10 unidades do mesmo produto")
    void addItem_ultrapassaMaximo_devolve400() {
        Product vaso = product(1, "12.99");
        Material pla = material(1);
        Color branco = color(1, pla);
        stubCatalogo(vaso, pla, branco);
        when(cartItemRepository.findByUserIdAndProductIdAndMaterialIdAndColorId(USER_ID, 1, 1, 1))
                .thenReturn(Optional.of(cartItem(vaso, pla, branco, 9)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(USER_ID, new AddCartItemRequest(1, 1, 1, 2)));

        assertEquals(400, ex.getStatusCode().value());
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    @DisplayName("addItem recusa com 400 quando a cor não pertence ao material escolhido")
    void addItem_corDeOutroMaterial_devolve400() {
        Product vaso = product(1, "12.99");
        Material pla = material(1);
        Color corDoPetg = color(7, material(2));
        stubCatalogo(vaso, pla, corDoPetg);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(USER_ID, new AddCartItemRequest(1, 1, 7, 1)));

        assertEquals(400, ex.getStatusCode().value());
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    @DisplayName("addItem recusa com 404 um produto inativo")
    void addItem_produtoInativo_devolve404() {
        Product inativo = product(1, "12.99");
        inativo.setActive(false);
        when(productRepository.findById(1)).thenReturn(Optional.of(inativo));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(USER_ID, new AddCartItemRequest(1, 1, 1, 1)));

        assertEquals(404, ex.getStatusCode().value());
        verify(cartItemRepository, never()).save(any());
    }

    // ---------- updateQuantity ----------

    @Test
    @DisplayName("updateQuantity altera a quantidade e o total é recalculado")
    void updateQuantity_alteraQuantidade() {
        Material pla = material(1);
        CartItem vaso = cartItem(product(1, "12.99"), pla, color(1, pla), 1);
        when(cartItemRepository.findByIdAndUserId(10, USER_ID)).thenReturn(Optional.of(vaso));
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of(vaso));

        CartResponse cart = cartService.updateQuantity(USER_ID, 10, new UpdateCartItemRequest(3));

        assertEquals(3, vaso.getQuantity());
        assertEquals(0, new BigDecimal("38.97").compareTo(cart.total()));
        verify(cartItemRepository).save(vaso);
    }

    @Test
    @DisplayName("updateQuantity devolve 404 se o item não for do cliente")
    void updateQuantity_itemDeOutroCliente_devolve404() {
        when(cartItemRepository.findByIdAndUserId(10, USER_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.updateQuantity(USER_ID, 10, new UpdateCartItemRequest(3)));

        assertEquals(404, ex.getStatusCode().value());
        verify(cartItemRepository, never()).save(any());
    }

    // ---------- removeItem ----------

    @Test
    @DisplayName("removeItem apaga o item do carrinho do cliente")
    void removeItem_apagaItem() {
        Material pla = material(1);
        CartItem vaso = cartItem(product(1, "12.99"), pla, color(1, pla), 1);
        when(cartItemRepository.findByIdAndUserId(10, USER_ID)).thenReturn(Optional.of(vaso));
        when(cartItemRepository.findByUserId(USER_ID)).thenReturn(List.of());

        CartResponse cart = cartService.removeItem(USER_ID, 10);

        verify(cartItemRepository).delete(vaso);
        assertTrue(cart.items().isEmpty());
    }

    @Test
    @DisplayName("removeItem devolve 404 e não apaga nada se o item não for do cliente")
    void removeItem_itemDeOutroCliente_devolve404() {
        when(cartItemRepository.findByIdAndUserId(10, USER_ID)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.removeItem(USER_ID, 10));

        assertEquals(404, ex.getStatusCode().value());
        verify(cartItemRepository, never()).delete(any());
    }
}