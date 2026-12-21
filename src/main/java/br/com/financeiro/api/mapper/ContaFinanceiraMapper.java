package br.com.financeiro.api.mapper;
import br.com.financeiro.api.dto.output.ContaFinanceiraResponse;
import br.com.financeiro.conta.ContaResumo;
import org.springframework.stereotype.Component;
@Component
public class ContaFinanceiraMapper {
    public ContaFinanceiraResponse toResponse(ContaResumo c){
        return new ContaFinanceiraResponse(c.getId(), c.getNome(), c.getTipo(), c.getInstituicao(), c.getProprietario(), c.getProprietarioTipo(),
                c.getSaldoInicial(), c.getSaldoAtual(), c.getDataReferenciaSaldo(), c.isAtiva(), c.isPermiteSaldoNegativo());
    }
}
