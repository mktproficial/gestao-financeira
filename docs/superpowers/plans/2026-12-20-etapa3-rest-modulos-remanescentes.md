# Etapa 3 (continuação) - Módulos REST remanescentes

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Expor via REST os módulos remanescentes (cartões/faturas, parcelamentos, dívidas, relatórios, auditoria, backup) preservando regras financeiras e segurança.

**Architecture:** Manter services/repos existentes como fonte de regra/transação; adicionar controllers + DTOs input/output + mappers mínimos; padronizar erros via `ApiExceptionHandler`; proteger operações sensíveis (backup/restore/relatórios) com validação estrita, sem path arbitrário/comandos arbitrários.

**Tech Stack:** Java 21, Spring Boot 3.3.5, Spring Web/Security/Validation, JPA, Flyway, MySQL/H2 tests, JUnit 5, MockMvc.

**Spec:** Pedido do usuário na conversa (continuação Etapa 3) + decisões: Opção A HTTP Basic admin por env, sem alterar `V1__init.sql`, sem retornar entidades JPA.

## Global Constraints
- Não alterar `V1__init.sql`; não mudar regras contábeis; preservar services existentes.
- `spring.jpa.open-in-view=false`; sem lazy access fora de transação nos controllers.
- DTOs request/response separados; nunca retornar entidade JPA.
- `/api/**` autenticado (HTTP Basic admin por env); sem credencial hardcoded.
- Backup/restore e relatórios: sem path traversal, sem expor paths internos, sem comandos arbitrários vindos da API; restore exige confirmação explícita + credencial admin.
- CORS configurável; Swagger só quando habilitado por config/profile.

## Review Focus
- Restore backup recebendo caminho arbitrário/`..` -> deve rejeitar (esperado 400/403/regra) e não executar.
- Download/geração de relatório com nome/path malicioso -> rejeitar e não ler fora do diretório de relatórios.
- Pagamento/antecipação acima de saldo/devido ou em estado inválido -> 422 com erro de negócio, sem alterar saldo.
- Criação de parcelamento/cartão/fatura com IDs inexistentes/DTO inválido -> 400/404/422 coerente, sem efeito parcial.
- Endpoint financeiro sem auth -> 401; auth inválida tratada pelo Security (401) e acesso negado 403 quando aplicável.

---
