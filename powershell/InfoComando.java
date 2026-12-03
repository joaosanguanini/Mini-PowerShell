package powershell;

public class InfoComando
{
    public String nomeOriginal;

    public String nome;

    public String argumentos;

    public String descricao;

    public InfoComando(String nome, String argumentos, String descricao)
    {
        this.nomeOriginal = nome;
        this.nome = nome;
        this.argumentos = argumentos;
        this.descricao = descricao;
    }
}
