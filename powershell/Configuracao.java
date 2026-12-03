package powershell;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Configuracao
{
    private static final String PREFIXO_PADRAO = "mini powershell> ";
    private static final String VERSAO_PADRAO = "1.0.0";

    private Map<String, String> valores = new HashMap<>();

    public Configuracao()
    {
        try
        {
            List<String> linhas = LeitorArquivo.lerLinhas(acharArquivoConfig());
            for (String linha : linhas)
            {
                int posicaoIgual = Texto.posicaoDe(linha, '=');
                String aparada = Texto.aparar(linha);
                boolean comentario = aparada.length() > 0 && aparada.charAt(0) == '#';
                if (posicaoIgual > 0 && !comentario)
                {
                    String chave = Texto.aparar(Texto.subtexto(linha, 0, posicaoIgual));
                    String valor = Texto.subtexto(linha, posicaoIgual + 1, linha.length());
                    valores.put(chave, valor);
                }
            }
        }
        catch (Exception e)
        {
        }
    }

    private File acharArquivoConfig()
    {
        File naPastaAtual = new File("config.properties");
        if (naPastaAtual.exists())
        {
            return naPastaAtual;
        }
        try
        {
            File pastaClasses = new File(Configuracao.class.getProtectionDomain().getCodeSource().getLocation().toURI());

            File dentroDaPasta = new File(pastaClasses, "config.properties");
            if (dentroDaPasta.exists())
            {
                return dentroDaPasta;
            }
            File naPastaAcima = new File(pastaClasses.getParentFile(), "config.properties");
            if (naPastaAcima.exists())
            {
                return naPastaAcima;
            }
        }
        catch (Exception e)
        {
        }
        return naPastaAtual;
    }

    public String getPrefixoTerminal()
    {
        return valores.getOrDefault("terminal.prefixo", PREFIXO_PADRAO);
    }

    public String getVersao()
    {
        return valores.getOrDefault("terminal.versao", VERSAO_PADRAO);
    }
}
