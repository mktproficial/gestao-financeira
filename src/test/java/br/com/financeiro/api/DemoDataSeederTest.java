package br.com.financeiro.api;

import br.com.financeiro.config.DemoDataSeeder;
import br.com.financeiro.conta.ContaFinanceiraRepository;
import br.com.financeiro.movimentacao.MovimentacaoRepository;
import br.com.financeiro.orcamento.OrcamentoCategoriaRepository;
import br.com.financeiro.reserva.ReservaFinanceiraRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:seeder_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE")
@ActiveProfiles("h2test")
class DemoDataSeederTest {

    @Autowired DemoDataSeeder seeder;
    @Autowired ContaFinanceiraRepository contaRepo;
    @Autowired MovimentacaoRepository movRepo;
    @Autowired OrcamentoCategoriaRepository orcRepo;
    @Autowired ReservaFinanceiraRepository reservaRepo;

    @Test
    void devePopularBancoVazioDeFormaIdempotente() {
        boolean primeiraExecucao = seeder.popularSeVazio();
        assertTrue(primeiraExecucao);
        assertEquals(4, contaRepo.count());
        assertTrue(movRepo.count() >= 80);
        assertEquals(10, orcRepo.count());
        assertEquals(3, reservaRepo.count());

        // Segunda execução não deve duplicar dados
        boolean segundaExecucao = seeder.popularSeVazio();
        assertFalse(segundaExecucao);
        assertEquals(4, contaRepo.count());
    }
}
