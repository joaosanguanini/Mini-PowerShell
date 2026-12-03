package powershell;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LeitorArquivo
{
    public static final int TAMANHO_BUFFER = 1024;

    public static List<String> lerLinhas(File arquivo) throws IOException
    {
        List<String> linhas = new ArrayList<>();
        FileInputStream entrada = new FileInputStream(arquivo);

        try
        {
            byte[] buffer = new byte[TAMANHO_BUFFER];
            byte[] linha = new byte[TAMANHO_BUFFER];
            int tamanhoLinha = 0;

            int lidos = entrada.read(buffer);
            while (lidos != -1)
            {
                for (int i = 0; i < lidos; i++)
                {
                    byte b = buffer[i];
                    if (b == '\n')
                    {
                        linhas.add(converter(linha, tamanhoLinha));
                        tamanhoLinha = 0;
                    }
                    else
                    {
                        if (tamanhoLinha == linha.length)
                        {
                            linha = dobrarTamanho(linha);
                        }
                        linha[tamanhoLinha] = b;
                        tamanhoLinha = tamanhoLinha + 1;
                    }
                }
                lidos = entrada.read(buffer);
            }

            if (tamanhoLinha > 0)
            {
                linhas.add(converter(linha, tamanhoLinha));
            }
        }
        finally
        {
            entrada.close();
        }
        return linhas;
    }

    private static String converter(byte[] bytes, int tamanho)
    {
        if (tamanho > 0 && bytes[tamanho - 1] == '\r')
        {
            tamanho = tamanho - 1;
        }
        return Texto.decodificarUtf8(bytes, tamanho);
    }

    private static byte[] dobrarTamanho(byte[] antigo)
    {
        byte[] novo = new byte[antigo.length * 2];
        for (int i = 0; i < antigo.length; i++)
        {
            novo[i] = antigo[i];
        }
        return novo;
    }
}
