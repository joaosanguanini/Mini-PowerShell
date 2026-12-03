package powershell;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class ProtecaoDoTexto extends DocumentFilter
{
    private JanelaTerminal janela;

    public ProtecaoDoTexto(JanelaTerminal janela)
    {
        this.janela = janela;
    }

    @Override
    public void insertString(FilterBypass fb, int posicao, String texto, AttributeSet estilo) throws BadLocationException
    {
        if (posicao >= janela.getPosicaoPrompt())
        {
            super.insertString(fb, posicao, texto, estilo);
        }
    }

    @Override
    public void replace(FilterBypass fb, int posicao, int quantidade, String texto, AttributeSet estilo) throws BadLocationException
    {
        if (posicao >= janela.getPosicaoPrompt())
        {
            super.replace(fb, posicao, quantidade, texto, estilo);
        }
    }

    @Override
    public void remove(FilterBypass fb, int posicao, int quantidade) throws BadLocationException
    {
        if (posicao >= janela.getPosicaoPrompt())
        {
            super.remove(fb, posicao, quantidade);
        }
    }
}
