package br.uenp.frota.model;

public class Motorista {
    private String codigo;
    private String nome;
    private String endereco;
    private String cnh;
    private String setor;

    public Motorista() {}

    public Motorista(String codigo, String nome, String endereco, String cnh, String setor) {
        this.codigo = codigo;
        this.nome = nome;
        this.endereco = endereco;
        this.cnh = cnh;
        this.setor = setor;
    }

    public Motorista(String codigo, String nome, String cnh, String setor) {
        this.codigo = codigo;
        this.nome = nome;
        this.cnh = cnh;
        this.setor = setor;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public String getCnh() { return cnh; }
    public void setCnh(String cnh) { this.cnh = cnh; }

    public String getSetor() { return setor; }
    public void setSetor(String setor) { this.setor = setor; }

    @Override
    public String toString() {
        return codigo + " - " + nome + " (" + cnh + ")";
    }
}
