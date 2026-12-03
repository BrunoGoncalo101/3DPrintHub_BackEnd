package pt.utp.estg.pp.printhub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.utp.estg.pp.printhub.dto.ColorOptionDTO;
import pt.utp.estg.pp.printhub.entity.Color;
import pt.utp.estg.pp.printhub.repository.ColorRepository;

import java.util.List;

@RestController
@RequestMapping("/colors")
@Tag(name = "Catálogo - Cores", description = "Consulta pública das cores disponíveis para impressão")
public class PublicColorController {

    private final ColorRepository colorRepository;

    public PublicColorController(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    @GetMapping
    @Operation(summary = "Listar cores", description = "Devolve todas as cores ativas disponíveis no catálogo, incluindo código hexadecimal e material associado.")
    public List<ColorOptionDTO> listPublicColors(@RequestParam(required = false) Integer materialId) {
        List<Color> colors = (materialId != null)
                ? colorRepository.findByMaterialIdAndAvailableTrue(materialId)
                : colorRepository.findByAvailableTrue();

        return colors.stream()
                .map(c -> new ColorOptionDTO(
                        c.getId(),
                        c.getName(),
                        c.getHexCode(),
                        c.getMaterial().getId()
                ))
                .toList();
    }
}