package powershell;

public class Terminal
{
    private Configuracao config;
    private Comandos comandos;
    private JanelaTerminal janela;

    public Terminal(JanelaTerminal janela)
    {
        this.janela = janela;
        this.config = new Configuracao();
        this.comandos = new Comandos(janela);
    }

    public String getPrefixo()
    {
        return config.getPrefixoTerminal();
    }

    public String getVersao()
    {
        return config.getVersao();
    }

    public String getNomeAjuda()
    {
        return comandos.nomeAtual("ajuda");
    }

    public void processarComando(String entrada)
    {
        comandos.executar(entrada);
    }
}
