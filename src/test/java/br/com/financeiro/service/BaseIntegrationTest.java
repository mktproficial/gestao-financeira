package br.com.financeiro.service;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(args = {"--no-cli"})
@Transactional
public abstract class BaseIntegrationTest {
}
