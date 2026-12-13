package unicam.hackHub.services;

public interface ISistemaPagamento {

    EsitoPagamento erogaPremio(String teamId, double importo);
}