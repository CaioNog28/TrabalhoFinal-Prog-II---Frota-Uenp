package br.uenp.frota.model;

import java.time.LocalDateTime;

public class Utilizacao {
    private String codigo;
    private Veiculo veiculo;
    private Motorista motorista;
    private LocalDateTime dataRetirada;
    private LocalDateTime dataDevolucao;

    public Utilizacao() {}

    public Utilizacao(String codigo, Veiculo veiculo, Motorista motorista, LocalDateTime dataRetirada, LocalDateTime dataDevolucao) {
        this.codigo = codigo;
        this.veiculo = veiculo;
        this.motorista = motorista;
        this.dataRetirada = dataRetirada;
        this.dataDevolucao = dataDevolucao;
    }
    // ✅ Construtor auxiliar usado apenas para exibir textos formatados no ListView
    public Utilizacao(String descricao) {
        this.codigo = descricao; // aproveita o campo 'codigo' para armazenar o texto
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }

    public Motorista getMotorista() { return motorista; }
    public void setMotorista(Motorista motorista) { this.motorista = motorista; }

    public LocalDateTime getDataRetirada() { return dataRetirada; }
    public void setDataRetirada(LocalDateTime dataRetirada) { this.dataRetirada = dataRetirada; }

    public LocalDateTime getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDateTime dataDevolucao) { this.dataDevolucao = dataDevolucao; }

    @Override
    public String toString() {
        return codigo; // mantém apenas o texto passado via construtor
    }

}
