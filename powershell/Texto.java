package powershell;

import java.util.ArrayList;
import java.util.List;

public class Texto
{
    public static String[] separarArgumentos(String entrada)
    {
        List<String> partes = new ArrayList<>();
        String atual = "";
        boolean dentroDasAspas = false;
        boolean palavraAberta = false;

        for (int i = 0; i < entrada.length(); i++)
        {
            char c = entrada.charAt(i);
            boolean ehEspaco = (c == ' ' || c == '\t' || c == '\n' || c == '\r');

            if (c == '"')
            {
                dentroDasAspas = !dentroDasAspas;
                palavraAberta = true;
            }
            else if (ehEspaco && !dentroDasAspas)
            {
                if (palavraAberta)
                {
                    partes.add(atual);
                    atual = "";
                    palavraAberta = false;
                }
            }
            else
            {
                atual = atual + c;
                palavraAberta = true;
            }
        }
        if (palavraAberta)
        {
            partes.add(atual);
        }

        String[] resultado = new String[partes.size()];
        for (int i = 0; i < resultado.length; i++)
        {
            resultado[i] = partes.get(i);
        }
        return resultado;
    }

    public static boolean vazio(String texto)
    {
        for (int i = 0; i < texto.length(); i++)
        {
            if (texto.charAt(i) > ' ')
            {
                return false;
            }
        }
        return true;
    }

    public static String aparar(String texto)
    {
        int inicio = 0;
        int fim = texto.length();
        while (inicio < fim && texto.charAt(inicio) <= ' ')
        {
            inicio = inicio + 1;
        }
        while (fim > inicio && texto.charAt(fim - 1) <= ' ')
        {
            fim = fim - 1;
        }
        return subtexto(texto, inicio, fim);
    }

    public static String minusculas(String texto)
    {
        String saida = "";
        for (int i = 0; i < texto.length(); i++)
        {
            char c = texto.charAt(i);
            if (c >= 'A' && c <= 'Z')
            {
                c = (char) (c + 32);
            }
            saida = saida + c;
        }
        return saida;
    }

    public static String subtexto(String texto, int inicio, int fim)
    {
        String saida = "";
        for (int i = inicio; i < fim; i++)
        {
            saida = saida + texto.charAt(i);
        }
        return saida;
    }

    public static int posicaoDe(String texto, char procurado)
    {
        for (int i = 0; i < texto.length(); i++)
        {
            if (texto.charAt(i) == procurado)
            {
                return i;
            }
        }
        return -1;
    }

    public static long converterParaLong(String texto)
    {
        if (texto.length() == 0)
        {
            throw new NumberFormatException("texto vazio");
        }

        int i = 0;
        boolean negativo = false;
        char primeiro = texto.charAt(0);
        if (primeiro == '-' || primeiro == '+')
        {
            negativo = (primeiro == '-');
            i = 1;
            if (texto.length() == 1)
            {
                throw new NumberFormatException("falta o número");
            }
        }

        long numero = 0;
        while (i < texto.length())
        {
            char c = texto.charAt(i);
            if (c < '0' || c > '9')
            {
                throw new NumberFormatException("caractere inválido: " + c);
            }
            int digito = c - '0';
            if (numero > (Long.MAX_VALUE - digito) / 10)
            {
                throw new NumberFormatException("número grande demais");
            }
            numero = numero * 10 + digito;
            i = i + 1;
        }

        if (negativo)
        {
            return -numero;
        }
        return numero;
    }

    public static String direita(String texto, int largura)
    {
        String saida = texto;
        while (saida.length() < largura)
        {
            saida = saida + " ";
        }
        return saida;
    }

    public static String esquerda(String texto, int largura)
    {
        String espacos = "";
        for (int i = texto.length(); i < largura; i++)
        {
            espacos = espacos + " ";
        }
        return espacos + texto;
    }

    public static String decodificarUtf8(byte[] bytes, int tamanho)
    {
        StringBuilder saida = new StringBuilder();
        int i = 0;
        while (i < tamanho)
        {
            int b = valorDoByte(bytes[i]);
            int codigo;
            int extras;

            if (b <= 127)
            {
                codigo = b;
                extras = 0;
            }
            else if (b >= 192 && b <= 223)
            {
                codigo = b - 192;
                extras = 1;
            }
            else if (b >= 224 && b <= 239)
            {
                codigo = b - 224;
                extras = 2;
            }
            else if (b >= 240 && b <= 247)
            {
                codigo = b - 240;
                extras = 3;
            }
            else
            {
                saida.append('�');
                i = i + 1;
                continue;
            }

            boolean valido = (i + extras < tamanho);
            for (int k = 1; valido && k <= extras; k++)
            {
                int proximo = valorDoByte(bytes[i + k]);
                if (proximo < 128 || proximo > 191)
                {
                    valido = false;
                }
                else
                {
                    codigo = codigo * 64 + (proximo - 128);
                }
            }

            if (!valido)
            {
                saida.append('�');
                i = i + 1;
                continue;
            }

            if (codigo < 65536)
            {
                saida.append((char) codigo);
            }
            else
            {
                codigo = codigo - 65536;
                saida.append((char) (55296 + codigo / 1024));
                saida.append((char) (56320 + codigo % 1024));
            }
            i = i + extras + 1;
        }
        return saida.toString();
    }

    private static int valorDoByte(byte b)
    {
        int valor = b;
        if (valor < 0)
        {
            valor = valor + 256;
        }
        return valor;
    }

    public static int comparar(String a, String b)
    {
        String x = minusculas(a);
        String y = minusculas(b);
        int menorTamanho = x.length();
        if (y.length() < menorTamanho)
        {
            menorTamanho = y.length();
        }
        for (int i = 0; i < menorTamanho; i++)
        {
            if (x.charAt(i) != y.charAt(i))
            {
                return x.charAt(i) - y.charAt(i);
            }
        }
        return x.length() - y.length();
    }
}
