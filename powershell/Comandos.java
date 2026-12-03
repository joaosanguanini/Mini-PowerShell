package powershell;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Comandos
{
    private JanelaTerminal janela;

    private List<InfoComando> listaComandos = new ArrayList<>();

    private List<String> historico = new ArrayList<>();

    private File diretorioAtual;

    public Comandos(JanelaTerminal janela)
    {
        this.janela = janela;

        this.diretorioAtual = Caminho.resolver(new File("/"), System.getProperty("user.dir"));

        cadastrar("ajuda", "", "Exibe esta lista de comandos.");
        cadastrar("limpar", "", "Limpa a tela do terminal.");
        cadastrar("sistema", "", "Exibe informações do sistema.");
        cadastrar("historico", "", "Exibe o histórico de comandos.");
        cadastrar("usuario", "", "Exibe o nome do usuário logado.");
        cadastrar("maquina", "", "Exibe o nome do computador.");
        cadastrar("escrever", "<texto>", "Imprime um texto na tela.");
        cadastrar("processos", "", "Lista os processos em execução.");
        cadastrar("matar", "<PID>", "Encerra um processo através do número dele.");
        cadastrar("ondeestou", "", "Exibe o caminho do diretório atual.");
        cadastrar("entrar", "<pasta>", "Navega para um diretório.");
        cadastrar("listar", "", "Lista arquivos e pastas.");
        cadastrar("novapasta", "<nome>", "Cria um diretório (aceita a/b/c).");
        cadastrar("novoarquivo", "<nome>", "Cria um novo arquivo vazio.");
        cadastrar("ler", "<arquivo>", "Lê e exibe o texto de um arquivo.");
        cadastrar("copiar", "<origem> <destino>", "Copia arquivo ou pasta.");
        cadastrar("renomear", "<origem> <destino>", "Renomeia/move arquivos e pastas.");
        cadastrar("apagar", "[-r] <item>", "Exclui arquivo ou pasta (-r: com conteúdo).");
        cadastrar("existe", "<item>", "Verifica se um arquivo ou pasta existe.");
        cadastrar("renomearcomando", "<atual> <novo>", "Muda o nome de um comando (até fechar).");
        cadastrar("olha", "<texto>", "Imprime um texto na tela.");
    }

    private void cadastrar(String nome, String argumentos, String descricao)
    {
        listaComandos.add(new InfoComando(nome, argumentos, descricao));
    }

    private InfoComando procurarComando(String nome)
    {
        for (InfoComando info : listaComandos)
        {
            if (info.nome.equals(nome))
            {
                return info;
            }
        }
        return null;
    }

    public String nomeAtual(String nomeOriginal)
    {
        for (InfoComando info : listaComandos)
        {
            if (info.nomeOriginal.equals(nomeOriginal))
            {
                return info.nome;
            }
        }
        return nomeOriginal;
    }

    public void executar(String entrada)
    {
        if (entrada == null || Texto.vazio(entrada))
        {
            return;
        }
        historico.add(entrada);

        String[] args = Texto.separarArgumentos(entrada);
        if (args.length == 0)
        {
            return;
        }
        String nomeDigitado = Texto.minusculas(args[0]);

        InfoComando info = procurarComando(nomeDigitado);
        if (info == null)
        {
            janela.imprimir(nomeDigitado + " : Comando não reconhecido pelo terminal customizado.\n\n");
            return;
        }

        try
        {
            switch (info.nomeOriginal)
            {
                case "ajuda":           mostrarAjuda(); break;
                case "limpar":          janela.limparTela(); break;
                case "sistema":         mostrarSistema(); break;
                case "historico":       mostrarHistorico(); break;
                case "usuario":         mostrarUsuario(); break;
                case "maquina":         mostrarMaquina(); break;
                case "escrever":        escrever(args); break;
                case "processos":       listarProcessos(); break;
                case "matar":           matarProcesso(args); break;
                case "ondeestou":       ondeEstou(); break;
                case "entrar":          entrar(args); break;
                case "listar":          listar(); break;
                case "novapasta":       novaPasta(args); break;
                case "novoarquivo":     novoArquivo(args); break;
                case "ler":             ler(args); break;
                case "copiar":          copiar(args); break;
                case "renomear":        renomear(args); break;
                case "apagar":          apagar(args); break;
                case "existe":          existe(args); break;
                case "renomearcomando": renomearComando(args); break;
                case "olha":        escrever(args); break;
            }
        }
        catch (Exception e)
        {
            janela.imprimir("Erro ao executar comando: " + e.getMessage() + "\n\n");
        }
    }

    private File resolverCaminho(String caminhoDigitado)
    {
        return Caminho.resolver(diretorioAtual, caminhoDigitado);
    }

    private void mostrarAjuda()
    {
        String saida = "Comandos Disponíveis no Meu Terminal:\n";
        saida = saida + "----------------------------------------------------------------------\n";
        for (InfoComando info : listaComandos)
        {
            String uso = info.nome;
            if (info.argumentos.length() > 0)
            {
                uso = uso + " " + info.argumentos;
            }
            saida = saida + Texto.direita(uso, 34) + " " + info.descricao + "\n";
        }
        saida = saida + "\n";
        janela.imprimir(saida);
    }

    private void mostrarSistema()
    {
        janela.imprimir("\nTerminal Customizado\n\n");
    }

    private void mostrarHistorico()
    {
        janela.imprimir("\n  Id Comando\n  -- -------\n");
        for (int i = 0; i < historico.size(); i++)
        {
            String numero = Texto.esquerda("" + (i + 1), 4);
            janela.imprimir(numero + " " + historico.get(i) + "\n");
        }
        janela.imprimir("\n");
    }

    private void mostrarUsuario()
    {
        String usuario = System.getProperty("user.name");
        if (usuario == null)
        {
            usuario = "Usuário não encontrado";
        }
        janela.imprimir(usuario + "\n\n");
    }

    private void mostrarMaquina()
    {
        String nome = System.getenv("COMPUTERNAME");
        if (nome == null)
        {
            nome = System.getenv("HOSTNAME");
        }
        if (nome == null)
        {
            try
            {
                List<String> linhas = LeitorArquivo.lerLinhas(new File("/etc/hostname"));
                if (linhas.size() > 0)
                {
                    nome = Texto.aparar(linhas.get(0));
                }
            }
            catch (Exception e)
            {
            }
        }
        if (nome == null)
        {
            nome = "Desconhecido";
        }
        janela.imprimir(nome + "\n\n");
    }

    private void escrever(String[] args)
    {
        if (args.length <= 1)
        {
            janela.imprimir("\n");
            return;
        }
        String texto = "";
        for (int i = 1; i < args.length; i++)
        {
            texto = texto + args[i] + " ";
        }
        janela.imprimir(Texto.aparar(texto) + "\n\n");
    }

    private void listarProcessos()
    {
        String saida = "\n   Id Nome do Processo\n   -- ----------------\n";
        Object[] processos = ProcessHandle.allProcesses().toArray();
        for (Object item : processos)
        {
            ProcessHandle processo = (ProcessHandle) item;
            String comando = processo.info().command().orElse("");
            if (!comando.isEmpty())
            {
                String nomePrograma = new File(comando).getName();
                saida = saida + Texto.esquerda("" + processo.pid(), 5) + " " + nomePrograma + "\n";
            }
        }
        saida = saida + "\n";
        janela.imprimir(saida);
    }

    private void matarProcesso(String[] args)
    {
        if (args.length < 2)
        {
            janela.imprimir("Uso: matar <PID>\n\n");
            return;
        }
        try
        {
            long pid = Texto.converterParaLong(args[args.length - 1]);

            if (pid == ProcessHandle.current().pid())
            {
                janela.imprimir("Você não pode encerrar o próprio terminal.\n\n");
                return;
            }

            if (ProcessHandle.of(pid).isPresent())
            {
                ProcessHandle processo = ProcessHandle.of(pid).get();
                processo.destroy();
                janela.imprimir("Sinal de término enviado ao processo " + pid + "\n");
            }
            else
            {
                janela.imprimir("Processo não encontrado.\n");
            }
            janela.imprimir("\n");
        }
        catch (Exception e)
        {
            janela.imprimir("Número de processo inválido.\n\n");
        }
    }

    private void ondeEstou()
    {
        janela.imprimir("Você está em:\n" + diretorioAtual.getPath() + "\n\n");
    }

    private void entrar(String[] args)
    {
        if (args.length < 2)
        {
            ondeEstou();
            return;
        }
        File novaPasta = resolverCaminho(args[1]);
        if (novaPasta.exists() && novaPasta.isDirectory())
        {
            diretorioAtual = novaPasta;
        }
        else
        {
            janela.imprimir("Esta pasta não existe.\n\n");
        }
    }

    private void listar()
    {
        File[] itens = diretorioAtual.listFiles();
        if (itens == null)
        {
            janela.imprimir("Sem permissão para ler esta pasta.\n\n");
            return;
        }
        Arquivos.ordenar(itens);

        String saida = "\n    Pasta: " + diretorioAtual.getPath() + "\n\n";
        saida = saida + "Tipo     Tamanho        Nome\n----     -------        ----\n";
        for (File item : itens)
        {
            String tipo;
            String tamanho;
            if (item.isDirectory())
            {
                tipo = "Pasta";
                tamanho = "";
            }
            else
            {
                tipo = "Arq  ";
                tamanho = "" + item.length();
            }
            saida = saida + tipo + "     " + Texto.esquerda(tamanho, 14) + " " + item.getName() + "\n";
        }
        saida = saida + "\n";
        janela.imprimir(saida);
    }

    private void novaPasta(String[] args)
    {
        if (args.length < 2)
        {
            janela.imprimir("Uso: novapasta <nome>\n\n");
            return;
        }
        File pasta = resolverCaminho(args[1]);
        if (pasta.exists())
        {
            janela.imprimir("Essa pasta já existe.\n\n");
        }
        else if (Arquivos.criarPastas(pasta))
        {
            janela.imprimir("Pasta criada!\n\n");
        }
        else
        {
            janela.imprimir("Erro ao criar a pasta.\n\n");
        }
    }

    private void novoArquivo(String[] args)
    {
        if (args.length < 2)
        {
            janela.imprimir("Uso: novoarquivo <nome_do_arquivo>\n\n");
            return;
        }
        File arquivo = resolverCaminho(args[1]);
        try
        {
            if (Arquivos.criarArquivo(arquivo))
            {
                janela.imprimir("Arquivo criado com sucesso: " + arquivo.getName() + "\n\n");
            }
            else
            {
                janela.imprimir("O arquivo já existe.\n\n");
            }
        }
        catch (Exception e)
        {
            janela.imprimir("Erro ao criar arquivo: " + e.getMessage() + "\n\n");
        }
    }

    private void ler(String[] args)
    {
        if (args.length < 2)
        {
            janela.imprimir("Uso: ler <nome_do_arquivo>\n\n");
            return;
        }
        File arquivo = resolverCaminho(args[1]);
        if (!arquivo.exists() || !arquivo.isFile())
        {
            janela.imprimir("Arquivo não encontrado ou é uma pasta.\n\n");
            return;
        }
        try
        {
            List<String> linhas = LeitorArquivo.lerLinhas(arquivo);

            StringBuilder saida = new StringBuilder();
            for (String linha : linhas)
            {
                saida.append(linha);
                saida.append("\n");
            }
            saida.append("\n");
            janela.imprimir(saida.toString());
        }
        catch (Exception e)
        {
            janela.imprimir("Erro ao ler o arquivo.\n\n");
        }
    }

    private void copiar(String[] args)
    {
        if (args.length < 3)
        {
            janela.imprimir("Uso: copiar <origem> <destino>\n\n");
            return;
        }
        File origem = resolverCaminho(args[1]);
        File destino = resolverCaminho(args[2]);
        if (!origem.exists())
        {
            janela.imprimir("O item de origem não existe.\n\n");
            return;
        }
        if (destino.exists())
        {
            janela.imprimir("O destino já existe.\n\n");
            return;
        }
        try
        {
            Arquivos.copiar(origem, destino);
            janela.imprimir("Cópia realizada com sucesso.\n\n");
        }
        catch (Exception e)
        {
            janela.imprimir("Erro ao copiar: " + e.getMessage() + "\n\n");
        }
    }

    private void renomear(String[] args)
    {
        if (args.length < 3)
        {
            janela.imprimir("Uso: renomear <origem> <destino>\n\n");
            return;
        }
        File origem = resolverCaminho(args[1]);
        File destino = resolverCaminho(args[2]);
        if (!origem.exists())
        {
            janela.imprimir("O item de origem não existe.\n\n");
            return;
        }
        if (destino.exists())
        {
            janela.imprimir("O destino já existe.\n\n");
            return;
        }
        try
        {
            Arquivos.mover(origem, destino);
            janela.imprimir("Operação realizada com sucesso.\n\n");
        }
        catch (Exception e)
        {
            janela.imprimir("Erro ao mover/renomear: " + e.getMessage() + "\n\n");
        }
    }

    private void apagar(String[] args)
    {
        boolean comConteudo = args.length >= 3 && args[1].equals("-r");
        if (args.length < 2 || (args[1].equals("-r") && !comConteudo))
        {
            janela.imprimir("Uso: apagar [-r] <nome_do_item>\n\n");
            return;
        }

        String nome;
        if (comConteudo)
        {
            nome = args[2];
        }
        else
        {
            nome = args[1];
        }
        File item = resolverCaminho(nome);
        if (!item.exists())
        {
            janela.imprimir("O item não existe.\n\n");
            return;
        }

        boolean apagou;
        if (comConteudo)
        {
            apagou = Arquivos.apagarRecursivo(item);
        }
        else
        {
            apagou = item.delete();
        }

        if (apagou)
        {
            janela.imprimir("Removido com sucesso.\n\n");
        }
        else
        {
            janela.imprimir("Erro ao remover. Pasta com conteúdo? Use apagar -r <pasta>.\n\n");
        }
    }

    private void existe(String[] args)
    {
        if (args.length < 2)
        {
            janela.imprimir("Uso: existe <caminho>\n\n");
            return;
        }
        File item = resolverCaminho(args[1]);
        if (item.exists())
        {
            janela.imprimir("Sim\n\n");
        }
        else
        {
            janela.imprimir("Não\n\n");
        }
    }

    private void renomearComando(String[] args)
    {
        if (args.length < 3)
        {
            janela.imprimir("Uso: " + Texto.minusculas(args[0]) + " <nome_atual> <nome_novo>\n\n");
            return;
        }
        String atual = Texto.minusculas(args[1]);
        String novo = Texto.minusculas(args[2]);

        InfoComando info = procurarComando(atual);
        if (info == null)
        {
            janela.imprimir("Comando '" + atual + "' não existe.\n\n");
            return;
        }
        if (procurarComando(novo) != null)
        {
            janela.imprimir("Já existe um comando chamado '" + novo + "'.\n\n");
            return;
        }
        if (Texto.vazio(novo) || Texto.posicaoDe(novo, ' ') >= 0)
        {
            janela.imprimir("Nome inválido.\n\n");
            return;
        }

        info.nome = novo;
        janela.imprimir("Comando '" + atual + "' agora se chama '" + novo + "'.\n\n");
    }
}
