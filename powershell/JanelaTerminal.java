package powershell;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.text.AbstractDocument;

public class JanelaTerminal extends JFrame
{
    private JTextArea areaTexto;

    private Terminal terminal;

    private int posicaoPrompt = 0;

    private List<String> historicoComandos = new ArrayList<>();
    private int indiceHistorico = 0;

    public JanelaTerminal()
    {
        setTitle("Mini PowerShell");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        areaTexto = new JTextArea();
        areaTexto.setBackground(new Color(1, 36, 86));
        areaTexto.setForeground(Color.WHITE);
        areaTexto.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaTexto.setCaretColor(Color.WHITE);

        ((AbstractDocument) areaTexto.getDocument()).setDocumentFilter(new ProtecaoDoTexto(this));

        JScrollPane rolagem = new JScrollPane(areaTexto);
        rolagem.setBorder(null);
        add(rolagem, BorderLayout.CENTER);

        terminal = new Terminal(this);

        areaTexto.addKeyListener(new KeyAdapter()
        {
            @Override
            public void keyPressed(KeyEvent tecla)
            {
                if (tecla.getKeyCode() == KeyEvent.VK_ENTER)
                {
                    tecla.consume();
                    teclaEnter();
                }
                else if (tecla.getKeyCode() == KeyEvent.VK_UP)
                {
                    tecla.consume();
                    teclaParaCima();
                }
                else if (tecla.getKeyCode() == KeyEvent.VK_DOWN)
                {
                    tecla.consume();
                    teclaParaBaixo();
                }
            }
        });

        imprimir("Mini PowerShell v" + terminal.getVersao() + "\nProjeto acadêmico em Java. Digite '" + terminal.getNomeAjuda() + "' para ver os comandos.\n\n");
        imprimirPrompt();
    }

    private void teclaEnter()
    {
        try
        {
            int tamanhoTotal = areaTexto.getDocument().getLength();
            String comando = areaTexto.getText(posicaoPrompt, tamanhoTotal - posicaoPrompt);

            if (!Texto.vazio(comando))
            {
                historicoComandos.add(comando);
            }
            indiceHistorico = historicoComandos.size();

            posicaoPrompt = areaTexto.getDocument().getLength();
            imprimir("\n");
            terminal.processarComando(comando);
        }
        catch (Exception erro)
        {
            erro.printStackTrace();
        }
        imprimirPrompt();
    }

    private void teclaParaCima()
    {
        if (indiceHistorico > 0)
        {
            indiceHistorico = indiceHistorico - 1;
            substituirComandoAtual(historicoComandos.get(indiceHistorico));
        }
    }

    private void teclaParaBaixo()
    {
        int ultimo = historicoComandos.size() - 1;
        if (indiceHistorico < ultimo)
        {
            indiceHistorico = indiceHistorico + 1;
            substituirComandoAtual(historicoComandos.get(indiceHistorico));
        }
        else if (indiceHistorico == ultimo)
        {
            indiceHistorico = indiceHistorico + 1;
            substituirComandoAtual("");
        }
    }

    private void substituirComandoAtual(String novoComando)
    {
        try
        {
            areaTexto.replaceRange(novoComando, posicaoPrompt, areaTexto.getDocument().getLength());
            areaTexto.setCaretPosition(areaTexto.getDocument().getLength());
        }
        catch (IllegalArgumentException erro)
        {
            erro.printStackTrace();
        }
    }

    public void imprimir(String texto)
    {
        int posicaoGuardada = posicaoPrompt;
        posicaoPrompt = 0;
        areaTexto.append(texto);
        posicaoPrompt = posicaoGuardada;
        areaTexto.setCaretPosition(areaTexto.getDocument().getLength());
    }

    public void limparTela()
    {
        posicaoPrompt = 0;
        areaTexto.setText("");
    }

    public void imprimirPrompt()
    {
        imprimir(terminal.getPrefixo());
        posicaoPrompt = areaTexto.getDocument().getLength();
        areaTexto.setCaretPosition(posicaoPrompt);
    }

    public int getPosicaoPrompt()
    {
        return posicaoPrompt;
    }
}
