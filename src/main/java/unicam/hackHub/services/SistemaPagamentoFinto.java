package unicam.hackHub.services;

import org.springframework.stereotype.Service;

@Service
public class SistemaPagamentoFinto implements ISistemaPagamento {

    @Override
    public EsitoPagamento erogaPremio(String teamId, double importo) {
        if (teamId == null || teamId.isBlank() || importo <= 0) {
            return EsitoPagamento.RIFIUTATO;
        }
        return EsitoPagamento.EROGATO;
    }
}
