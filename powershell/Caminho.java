package powershell;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Caminho
{
    public static boolean ehSeparador(char c)
    {
        return c == '/' || c == '\\';
    }

    public static boolean ehAbsoluto(String caminho)
    {
        if (caminho.length() == 0)
        {
            return false;
        }
        char primeiro = caminho.charAt(0);
        if (ehSeparador(primeiro))
        {
            return true;
        }
        boolean ehLetra = (primeiro >= 'a' && primeiro <= 'z') || (primeiro >= 'A' && primeiro <= 'Z');
        return ehLetra && caminho.length() >= 2 && caminho.charAt(1) == ':';
    }

    public static List<String> partes(String caminho)
    {
        List<String> lista = new ArrayList<>();
        String atual = "";
        for (int i = 0; i < caminho.length(); i++)
        {
            char c = caminho.charAt(i);
            if (ehSeparador(c))
            {
                if (atual.length() > 0)
                {
                    lista.add(atual);
                    atual = "";
                }
            }
            else
            {
                atual = atual + c;
            }
        }
        if (atual.length() > 0)
        {
            lista.add(atual);
        }
        return lista;
    }

    public static File resolver(File diretorioAtual, String digitado)
    {
        String completo;
        if (ehAbsoluto(digitado))
        {
            completo = digitado;
        }
        else
        {
            completo = diretorioAtual.getPath() + "/" + digitado;
        }
        List<String> todas = partes(completo);

        String raiz = "" + File.separatorChar;
        int inicio = 0;
        if (todas.size() > 0 && ehLetraDeDisco(todas.get(0)))
        {
            raiz = todas.get(0) + File.separatorChar;
            inicio = 1;
        }

        List<String> pilha = new ArrayList<>();
        for (int i = inicio; i < todas.size(); i++)
        {
            String parte = todas.get(i);
            if (parte.equals(".."))
            {
                if (pilha.size() > 0)
                {
                    pilha.remove(pilha.size() - 1);
                }
            }
            else if (!parte.equals("."))
            {
                pilha.add(parte);
            }
        }

        String resultado = raiz;
        for (int i = 0; i < pilha.size(); i++)
        {
            if (i > 0)
            {
                resultado = resultado + File.separatorChar;
            }
            resultado = resultado + pilha.get(i);
        }
        return new File(resultado);
    }

    private static boolean ehLetraDeDisco(String parte)
    {
        return parte.length() == 2 && parte.charAt(1) == ':';
    }
}
