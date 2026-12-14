package pt.utp.estg.pp.printhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ponto de entrada da API REST do 3D Print Hub.
 * <p>
 * Ativa a configuração automática do Spring Boot e as tarefas agendadas
 * ({@code @EnableScheduling}), usadas, por exemplo, na limpeza diária de ficheiros 3D antigos.
 */
@SpringBootApplication
@EnableScheduling
public class PrinthubApplication {

	/**
	 * Arranca a aplicação Spring Boot.
	 *
	 * @param args argumentos da linha de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(PrinthubApplication.class, args);
	}

}
