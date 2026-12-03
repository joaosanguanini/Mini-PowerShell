package powershell;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class Arquivos
{
    public static final int TAMANHO_BUFFER = 4096;

    public static boolean criarPastas(File pasta)
    {
        if (pasta.exists())
        {
            return pasta.isDirectory();
        }
        File pastaDeCima = pasta.getParentFile();
        if (pastaDeCima != null)
        {
            boolean deuCerto = criarPastas(pastaDeCima);
            if (!deuCerto)
            {
                return false;
            }
        }
        return pasta.mkdir();
    }

    public static boolean criarArquivo(File arquivo) throws IOException
    {
        if (arquivo.exists())
        {
            return false;
        }
        FileOutputStream saida = new FileOutputStream(arquivo);
        saida.close();
        return true;
    }

    public static void copiarArquivo(File origem, File destino) throws IOException
    {
        FileInputStream entrada = new FileInputStream(origem);
        FileOutputStream saida = new FileOutputStream(destino);
        try
        {
            byte[] buffer = new byte[TAMANHO_BUFFER];
            int lidos = entrada.read(buffer);
            while (lidos != -1)
            {
                saida.write(buffer, 0, lidos);
                lidos = entrada.read(buffer);
            }
        }
        finally
        {
            entrada.close();
            saida.close();
        }
    }

    public static void copiar(File origem, File destino) throws IOException
    {
        if (!origem.isDirectory())
        {
            copiarArquivo(origem, destino);
            return;
        }
        if (!destino.exists() && !destino.mkdir())
        {
            throw new IOException("não foi possível criar " + destino.getName());
        }
        File[] itens = origem.listFiles();
        if (itens != null)
        {
            for (File item : itens)
            {
                copiar(item, new File(destino, item.getName()));
            }
        }
    }

    public static void mover(File origem, File destino) throws IOException
    {
        if (estaDentroDe(destino, origem))
        {
            throw new IOException("não dá para mover uma pasta para dentro dela mesma");
        }
        copiar(origem, destino);
        if (!apagarRecursivo(origem))
        {
            throw new IOException("cópia feita, mas a origem não pôde ser apagada");
        }
    }

    public static boolean apagarRecursivo(File item)
    {
        if (item.isDirectory())
        {
            File[] itens = item.listFiles();
            if (itens != null)
            {
                for (File dentro : itens)
                {
                    if (!apagarRecursivo(dentro))
                    {
                        return false;
                    }
                }
            }
        }
        return item.delete();
    }

    private static boolean estaDentroDe(File filho, File pai)
    {
        String caminhoFilho = filho.getPath() + File.separatorChar;
        String caminhoPai = pai.getPath() + File.separatorChar;
        if (caminhoFilho.length() < caminhoPai.length())
        {
            return false;
        }
        for (int i = 0; i < caminhoPai.length(); i++)
        {
            if (caminhoFilho.charAt(i) != caminhoPai.charAt(i))
            {
                return false;
            }
        }
        return true;
    }

    public static void ordenar(File[] itens)
    {
        for (int i = 1; i < itens.length; i++)
        {
            File atual = itens[i];
            int j = i - 1;
            while (j >= 0 && vemDepois(itens[j], atual))
            {
                itens[j + 1] = itens[j];
                j = j - 1;
            }
            itens[j + 1] = atual;
        }
    }

    private static boolean vemDepois(File a, File b)
    {
        if (a.isDirectory() && !b.isDirectory())
        {
            return false;
        }
        if (!a.isDirectory() && b.isDirectory())
        {
            return true;
        }
        return Texto.comparar(a.getName(), b.getName()) > 0;
    }
}
