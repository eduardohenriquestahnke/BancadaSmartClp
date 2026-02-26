import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class InterfaceSmartClp extends JFrame {

    // Componentes principais
    private JTextField txtIp;
    private JTextField txtDb;
    private JTextField txtOffset;
    private JComboBox<String> comboTipo;
    private JTextField txtTamanho;
    private JTextField txtValorEscrita;
    private JLabel lblOperacao;
    private JPanel panelMapaBytes;
    private JPanel panelLegendaCores;

    // Botões
    private JButton btnConectar;
    private JButton btnDesconectar;
    private JButton btnModoLeitura;
    private JButton btnModoEscrita;
    private JButton btnExecutar;

    // Status de conexão
    private JLabel lblStatusConexao;
    private JPanel panelStatusConexao;

    // Painéis de resultado separados por IP (um em cima do outro)
    private JTextArea txtResultadoEstoque;
    private JTextArea txtResultadoExpedicao;
    private JPanel panelResultadosVerticais;

    // Variáveis de controle
    private boolean modoLeitura = true;
    private PlcConnector connector;
    private boolean conectado = false;

    // Mapa de bytes para monitoramento
    private JLabel[] quadradosMapa;
    private byte[] valoresBytesMapa;

    // Mapa de cores
    private Map<String, Color> mapaCores;

    // Fonte aumentada para todos os componentes
    private Font fontePadrao = new Font("Arial", Font.PLAIN, 14);
    private Font fonteTitulo = new Font("Arial", Font.BOLD, 16);
    private Font fonteStatus = new Font("Arial", Font.BOLD, 18);
    private Font fonteResultado = new Font("Monospaced", Font.PLAIN, 13);
    private Font fonteMapa = new Font("Monospaced", Font.BOLD, 12);

    public InterfaceSmartClp() {

        initMapaCores();
        initUI();
        setupListeners();

        // Configura estado inicial dos campos
        setModoLeitura();

    }

    private void initMapaCores() {

        mapaCores = new HashMap<>();
        mapaCores.put("00", new Color(240, 240, 240)); // Vazio - cinza claro
        mapaCores.put("01", new Color(0, 0, 0)); // Preto
        mapaCores.put("02", new Color(255, 0, 0)); // Vermelho
        mapaCores.put("03", new Color(0, 0, 255)); // Azul

    }

    private void initUI() {

        setTitle("Interface CLP Siemens S7");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Painel superior - Conexão com status mais visível
        JPanel panelConexao = new JPanel(new BorderLayout(10, 10));
        panelConexao.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(Color.GRAY), "Conexão CLP", TitledBorder.LEFT, TitledBorder.TOP,
                fonteTitulo));

        // Subpainel para os controles de conexão (lado esquerdo)
        JPanel panelControlesConexao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblIp = new JLabel("IP:");
        lblIp.setFont(fontePadrao);
        panelControlesConexao.add(lblIp);

        txtIp = new JTextField(15);
        txtIp.setText("10.74.241.");
        txtIp.setFont(fontePadrao);
        panelControlesConexao.add(txtIp);

        btnConectar = new JButton("Conectar");
        btnConectar.setFont(fontePadrao);
        btnConectar.setBackground(new Color(144, 238, 144));
        panelControlesConexao.add(btnConectar);

        btnDesconectar = new JButton("Desconectar");
        btnDesconectar.setFont(fontePadrao);
        btnDesconectar.setBackground(new Color(255, 182, 193));
        btnDesconectar.setEnabled(false);
        panelControlesConexao.add(btnDesconectar);

        // Status de conexão - CENTRALIZADO NO PAINEL
        panelStatusConexao = new JPanel(new GridBagLayout());
        panelStatusConexao.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelStatusConexao.setBackground(new Color(255, 200, 200));
        panelStatusConexao.setPreferredSize(new Dimension(280, 50));

        lblStatusConexao = new JLabel("DESCONECTADO");
        lblStatusConexao.setFont(fonteStatus);
        lblStatusConexao.setForeground(Color.RED);
        lblStatusConexao.setHorizontalAlignment(SwingConstants.CENTER);

        panelStatusConexao.add(lblStatusConexao);

        // Adiciona os subpainéis ao painel principal de conexão
        panelConexao.add(panelControlesConexao, BorderLayout.WEST);
        panelConexao.add(panelStatusConexao, BorderLayout.CENTER);

        add(panelConexao, BorderLayout.NORTH);

        // Painel central - Configurações e operações
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 15, 0));

        // Painel esquerdo - Configurações
        JPanel panelConfig = new JPanel(new GridBagLayout());
        panelConfig.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(Color.GRAY), "Configuração da Variável", TitledBorder.LEFT,
                TitledBorder.TOP, fonteTitulo));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Linha 0: DB
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblDb = new JLabel("DB Number:");
        lblDb.setFont(fontePadrao);
        panelConfig.add(lblDb, gbc);

        gbc.gridx = 1;
        txtDb = new JTextField(10);
        txtDb.setFont(fontePadrao);
        panelConfig.add(txtDb, gbc);

        // Linha 1: Offset
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel lblOffset = new JLabel("Offset:");
        lblOffset.setFont(fontePadrao);
        panelConfig.add(lblOffset, gbc);

        gbc.gridx = 1;
        txtOffset = new JTextField(10);
        txtOffset.setFont(fontePadrao);
        panelConfig.add(txtOffset, gbc);

        // Linha 2: Tipo
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblTipo = new JLabel("Tipo:");
        lblTipo.setFont(fontePadrao);
        panelConfig.add(lblTipo, gbc);

        gbc.gridx = 1;
        String[] tipos = { "Bit", "Byte", "Int", "Float", "String", "Block" };
        comboTipo = new JComboBox<>(tipos);
        comboTipo.setFont(fontePadrao);
        panelConfig.add(comboTipo, gbc);

        // Linha 3: Tamanho
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel lblTamanho = new JLabel("Tamanho:");
        lblTamanho.setFont(fontePadrao);
        panelConfig.add(lblTamanho, gbc);

        gbc.gridx = 1;
        txtTamanho = new JTextField(10);
        txtTamanho.setFont(fontePadrao);
        txtTamanho.setText("1");
        panelConfig.add(txtTamanho, gbc);

        // Linha 4: Valor para escrita
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel lblValor = new JLabel("Valor Escrita:");
        lblValor.setFont(fontePadrao);
        panelConfig.add(lblValor, gbc);

        gbc.gridx = 1;
        txtValorEscrita = new JTextField(10);
        txtValorEscrita.setFont(fontePadrao);
        panelConfig.add(txtValorEscrita, gbc);

        // Linha 5: Botões de modo
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel panelModo = new JPanel(new FlowLayout());
        btnModoLeitura = new JButton("Modo Leitura");
        btnModoLeitura.setFont(fontePadrao);
        btnModoLeitura.setBackground(new Color(173, 216, 230));

        btnModoEscrita = new JButton("Modo Escrita");
        btnModoEscrita.setFont(fontePadrao);
        btnModoEscrita.setBackground(Color.LIGHT_GRAY);

        panelModo.add(btnModoLeitura);
        panelModo.add(btnModoEscrita);
        panelConfig.add(panelModo, gbc);

        // Linha 6: Label de operação
        gbc.gridx = 0;
        gbc.gridy = 6;
        lblOperacao = new JLabel("Operação atual: LEITURA");
        lblOperacao.setFont(new Font("Arial", Font.BOLD, 16));
        lblOperacao.setForeground(new Color(0, 0, 139));
        panelConfig.add(lblOperacao, gbc);

        // Linha 7: Botão executar
        gbc.gridx = 0;
        gbc.gridy = 7;
        btnExecutar = new JButton("EXECUTAR OPERAÇÃO");
        btnExecutar.setFont(new Font("Arial", Font.BOLD, 16));
        btnExecutar.setBackground(new Color(255, 215, 0));
        btnExecutar.setPreferredSize(new Dimension(240, 35));
        panelConfig.add(btnExecutar, gbc);

        // Painel direito
        JPanel panelDireito = new JPanel(new BorderLayout(10, 10));

        // Painel superior direito - MAPA DE BYTES (28 quadrados - 4x6 + 1x4)
        JPanel panelMapaContainer = new JPanel(new BorderLayout());
        panelMapaContainer.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(Color.GRAY), "Mapa de Bytes - Estoque (28 posições)",
                TitledBorder.LEFT, TitledBorder.TOP, fonteTitulo));

        // Cria um painel principal com BoxLayout vertical para acomodar as diferentes
        // fileiras
        JPanel panelMapaCompleto = new JPanel();
        panelMapaCompleto.setLayout(new BoxLayout(panelMapaCompleto, BoxLayout.Y_AXIS));
        panelMapaCompleto.setBackground(Color.WHITE);

        // Inicializa o array de quadrados
        quadradosMapa = new JLabel[28];

        // Primeiras 4 fileiras com 6 quadrados cada (24 quadrados)
        for (int fileira = 0; fileira < 4; fileira++) {
            JPanel fileiraPanel = new JPanel(new GridLayout(1, 6, 5, 5));
            fileiraPanel.setBackground(Color.WHITE);

            for (int coluna = 0; coluna < 6; coluna++) {
                int indice = fileira * 6 + coluna;
                JLabel quadrado = new JLabel("00", SwingConstants.CENTER);
                quadrado.setOpaque(true);
                quadrado.setBackground(mapaCores.get("00"));
                quadrado.setForeground(Color.BLACK);
                quadrado.setFont(fonteMapa);
                quadrado.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                fileiraPanel.add(quadrado);

                quadradosMapa[indice] = quadrado;
            }

            panelMapaCompleto.add(fileiraPanel);
            panelMapaCompleto.add(Box.createRigidArea(new Dimension(0, 5))); // Espaço entre fileiras
        }

        // Última fileira com 4 quadrados
        JPanel fileiraFinalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        fileiraFinalPanel.setBackground(Color.WHITE);

        // Adiciona espaçadores para centralizar os 4 quadrados
        fileiraFinalPanel.add(Box.createHorizontalGlue());

        for (int coluna = 0; coluna < 4; coluna++) {
            int indice = 24 + coluna; // Índices 24, 25, 26, 27
            JLabel quadrado = new JLabel("00", SwingConstants.CENTER);
            quadrado.setOpaque(true);
            quadrado.setBackground(mapaCores.get("00"));
            quadrado.setForeground(Color.BLACK);
            quadrado.setFont(fonteMapa);
            quadrado.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            quadrado.setPreferredSize(new Dimension(45, 45)); // Tamanho fixo para alinhar com os outros
            fileiraFinalPanel.add(quadrado);

            quadradosMapa[indice] = quadrado;
        }

        fileiraFinalPanel.add(Box.createHorizontalGlue());
        panelMapaCompleto.add(fileiraFinalPanel);

        // Inicializa o array de valores
        valoresBytesMapa = new byte[28];

        panelMapaContainer.add(panelMapaCompleto, BorderLayout.CENTER);

        // Painel da legenda de cores (movido para baixo do mapa)
        panelLegendaCores = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelLegendaCores.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(Color.GRAY), "Legenda de Cores",
                TitledBorder.LEFT, TitledBorder.TOP, fontePadrao));

        adicionarItemLegenda("00", "Vazio");
        adicionarItemLegenda("01", "Preto");
        adicionarItemLegenda("02", "Vermelho");
        adicionarItemLegenda("03", "Azul");

        panelMapaContainer.add(panelLegendaCores, BorderLayout.SOUTH);

        panelDireito.add(panelMapaContainer, BorderLayout.NORTH);

        // Painel de resultados verticais
        panelResultadosVerticais = new JPanel();
        panelResultadosVerticais.setLayout(new BoxLayout(panelResultadosVerticais, BoxLayout.Y_AXIS));
        panelResultadosVerticais.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(Color.GRAY), "Resultados por Bancada", TitledBorder.LEFT,
                TitledBorder.TOP, fonteTitulo));

        // Resultado Estoque (10.74.241.10)
        JPanel panelEstoque = new JPanel(new BorderLayout());
        panelEstoque.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(new Color(70, 70, 180)), "BANCADA ESTOQUE - 10.74.241.10",
                TitledBorder.LEFT, TitledBorder.TOP, fontePadrao));

        txtResultadoEstoque = new JTextArea(7, 35);
        txtResultadoEstoque.setEditable(false);
        txtResultadoEstoque.setFont(fonteResultado);
        txtResultadoEstoque.setBackground(new Color(240, 248, 255)); // Azul bem claro
        JScrollPane scrollEstoque = new JScrollPane(txtResultadoEstoque);
        scrollEstoque.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panelEstoque.add(scrollEstoque, BorderLayout.CENTER);

        // Resultado Expedição (10.74.241.40)
        JPanel panelExpedicao = new JPanel(new BorderLayout());
        panelExpedicao.setBorder(BorderFactory.createTitledBorder(

                BorderFactory.createLineBorder(new Color(180, 70, 70)), "BANCADA EXPEDIÇÃO - 10.74.241.40",
                TitledBorder.LEFT, TitledBorder.TOP, fontePadrao));

        txtResultadoExpedicao = new JTextArea(7, 35);
        txtResultadoExpedicao.setEditable(false);
        txtResultadoExpedicao.setFont(fonteResultado);
        txtResultadoExpedicao.setBackground(new Color(255, 240, 245)); // Rosa bem claro
        JScrollPane scrollExpedicao = new JScrollPane(txtResultadoExpedicao);
        scrollExpedicao.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panelExpedicao.add(scrollExpedicao, BorderLayout.CENTER);

        // Adiciona os painéis ao painel vertical
        panelResultadosVerticais.add(panelEstoque);
        panelResultadosVerticais.add(Box.createRigidArea(new Dimension(0, 8))); // Espaço entre os painéis
        panelResultadosVerticais.add(panelExpedicao);

        JScrollPane scrollResultados = new JScrollPane(panelResultadosVerticais);
        scrollResultados.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollResultados.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollResultados.setPreferredSize(new Dimension(450, 350));

        panelDireito.add(scrollResultados, BorderLayout.CENTER);

        panelCentral.add(panelConfig);
        panelCentral.add(panelDireito);
        add(panelCentral, BorderLayout.CENTER);

        // Mantém o tamanho da janela próximo ao original
        setPreferredSize(new Dimension(1100, 850));
        pack();
        setLocationRelativeTo(null);

    }

    private void adicionarItemLegenda(String codigo, String descricao) {

        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JPanel corPanel = new JPanel();
        corPanel.setPreferredSize(new Dimension(25, 18));
        corPanel.setBackground(mapaCores.get(codigo));
        corPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        JLabel lblDesc = new JLabel(codigo + " = " + descricao);
        lblDesc.setFont(fontePadrao);

        item.add(corPanel);
        item.add(lblDesc);
        panelLegendaCores.add(item);

    }

    private void setupListeners() {

        btnModoLeitura.addActionListener(e -> setModoLeitura());
        btnModoEscrita.addActionListener(e -> setModoEscrita());
        btnConectar.addActionListener(e -> conectar());
        btnDesconectar.addActionListener(e -> desconectar());
        btnExecutar.addActionListener(e -> executarOperacao());

        comboTipo.addActionListener(e -> {
            String tipo = (String) comboTipo.getSelectedItem();

            boolean precisaTamanho = "String".equals(tipo) || "Block".equals(tipo);
            txtTamanho.setEnabled(precisaTamanho);

            if (!precisaTamanho) {
                txtTamanho.setText("1");
            }
        });
    }

    private void setModoLeitura() {

        modoLeitura = true;
        lblOperacao.setText("Operação atual: LEITURA");
        lblOperacao.setForeground(new Color(0, 0, 139));
        btnModoLeitura.setBackground(new Color(173, 216, 230));
        btnModoEscrita.setBackground(Color.LIGHT_GRAY);

        // Campo de escrita desativado no modo leitura
        txtValorEscrita.setEnabled(false);
        txtValorEscrita.setText("");

        // Campo tamanho: ativo apenas para String/Block (independente do modo)
        String tipo = (String) comboTipo.getSelectedItem();
        boolean precisaTamanho = "String".equals(tipo) || "Block".equals(tipo);
        txtTamanho.setEnabled(precisaTamanho);

    }

    private void setModoEscrita() {

        modoLeitura = false;
        lblOperacao.setText("Operação atual: ESCRITA");
        lblOperacao.setForeground(new Color(139, 0, 0));
        btnModoEscrita.setBackground(new Color(173, 216, 230));
        btnModoLeitura.setBackground(Color.LIGHT_GRAY);

        // Campo de escrita ativado no modo escrita
        txtValorEscrita.setEnabled(true);

        // Campo tamanho: ativo apenas para String/Block (independente do modo)
        String tipo = (String) comboTipo.getSelectedItem();
        boolean precisaTamanho = "String".equals(tipo) || "Block".equals(tipo);
        txtTamanho.setEnabled(precisaTamanho);

    }

    private void conectar() {

        String ip = txtIp.getText();

        try {

            connector = new PlcConnector(ip, 102);
            connector.connect();
            conectado = true;
            btnConectar.setEnabled(false);
            btnDesconectar.setEnabled(true);

            // Atualiza status de conexão - CONECTADO (centralizado)
            lblStatusConexao.setText("CONECTADO - " + ip);
            lblStatusConexao.setForeground(new Color(0, 150, 0));
            panelStatusConexao.setBackground(new Color(200, 255, 200));

            JOptionPane.showMessageDialog(this, "Conectado ao CLP " + ip + " com sucesso!");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this, "Erro ao conectar: " + ex.getMessage(), "Erro de Conexão",
                    JOptionPane.ERROR_MESSAGE);

        }
    }

    private void desconectar() {

        try {

            if (connector != null) {

                connector.disconnect();

            }

            conectado = false;
            btnConectar.setEnabled(true);
            btnDesconectar.setEnabled(false);

            // Atualiza status de conexão - DESCONECTADO (centralizado)
            lblStatusConexao.setText("DESCONECTADO");
            lblStatusConexao.setForeground(Color.RED);
            panelStatusConexao.setBackground(new Color(255, 200, 200));

            JOptionPane.showMessageDialog(this, "Desconectado do CLP");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this, "Erro ao desconectar: " + ex.getMessage(), "Erro",
                    JOptionPane.ERROR_MESSAGE);

        }
    }

    private void executarOperacao() {

        if (!conectado) {

            JOptionPane.showMessageDialog(this, "Conecte ao CLP primeiro!", "Erro", JOptionPane.WARNING_MESSAGE);
            return;

        }

        try {

            int db = Integer.parseInt(txtDb.getText());
            int offset = Integer.parseInt(txtOffset.getText());
            String tipo = (String) comboTipo.getSelectedItem();
            int tamanho = Integer.parseInt(txtTamanho.getText());

            if (modoLeitura) {

                realizarLeitura(db, offset, tipo, tamanho);

            } else {

                realizarEscrita(db, offset, tipo, tamanho);

            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(this, "Valores numéricos inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);

        }
    }

    private void realizarLeitura(int db, int offset, String tipo, int tamanho) {

        try {

            String ip = txtIp.getText();
            JTextArea targetTextArea;

            // Seleciona o painel de resultado baseado no IP
            if (ip.equals("10.74.241.10")) {

                targetTextArea = txtResultadoEstoque;

            } else if (ip.equals("10.74.241.40")) {

                targetTextArea = txtResultadoExpedicao;

            } else {

                JOptionPane.showMessageDialog(this,
                        "IP não reconhecido. Use 10.74.241.10 (Estoque) ou 10.74.241.40 (Expedição)");
                return;

            }

            targetTextArea.append("\n[" + new java.util.Date() + "] Executando leitura...\n");
            targetTextArea.append("IP: " + ip + " | DB: " + db + " | Offset: " + offset + " | Tipo: " + tipo + "\n");

            Object resultado = null;

            switch (tipo) {

                case "Bit":

                    int bit = Integer.parseInt(JOptionPane.showInputDialog(this, "Número do bit (0-7):"));
                    resultado = connector.readBit(db, offset, bit);
                    targetTextArea.append("Valor do bit: " + resultado + "\n");
                    targetTextArea.append("----------------------------------------\n");
                    break;

                case "Byte":

                    resultado = connector.readByte(db, offset);

                    // SÓ ATUALIZA O MAPA QUANDO APERTA O BOTÃO (Estoque)
                    if (ip.equals("10.74.241.10")) {
                        // Limpa todas as posições do mapa
                        for (int i = 0; i < 28; i++) {
                            valoresBytesMapa[i] = 0;
                            final int pos = i;
                            SwingUtilities.invokeLater(() -> {
                                quadradosMapa[pos].setText("00");
                                quadradosMapa[pos].setBackground(mapaCores.get("00"));
                            });
                        }

                        // Mostra o byte lido na primeira posição
                        byte valorByte = ((Number) resultado).byteValue();
                        atualizarQuadrado(0, valorByte);
                        valoresBytesMapa[0] = valorByte;
                        targetTextArea
                                .append(">>> Mapa atualizado - Posição 0: " + String.format("%02X", valorByte) + "\n");
                    }

                    targetTextArea
                            .append("Valor do byte: " + resultado + " (0x" + String.format("%02X", resultado) + ")\n");
                    targetTextArea.append("----------------------------------------\n");
                    break;

                case "Int":

                    resultado = connector.readInt(db, offset);
                    targetTextArea.append("Valor inteiro: " + resultado + "\n");
                    targetTextArea.append("----------------------------------------\n");
                    break;

                case "Float":

                    resultado = connector.readFloat(db, offset);
                    targetTextArea.append("Valor float: " + resultado + "\n");
                    targetTextArea.append("----------------------------------------\n");
                    break;

                case "String":

                    resultado = connector.readString(db, offset, tamanho);
                    targetTextArea.append("Valor string: '" + resultado + "'\n");
                    targetTextArea.append("----------------------------------------\n");
                    break;

                case "Block":

                byte[] block = connector.readBlock(db, offset, tamanho);
                targetTextArea.append("Dados do bloco (hex):\n");
            
                for (byte b : block) {
                    targetTextArea.append(String.format("%02X ", b));
                }
            
                targetTextArea.append("\n----------------------------------------\n");
            
                // SÓ ATUALIZA O MAPA QUANDO APERTA O BOTÃO (Estoque)
                if (ip.equals("10.74.241.10")) {
                    
                    // Primeiro, zera apenas as posições que serão substituídas (opcional, mas mantém consistência)
                    for (int i = 0; i < 28; i++) {
                        if (i < block.length) {
                            // Será preenchido com o valor do bloco
                        } else {
                            // Se o bloco for menor que 28, as posições restantes viram 00
                            valoresBytesMapa[i] = 0;
                            final int pos = i;
                            SwingUtilities.invokeLater(() -> {
                                quadradosMapa[pos].setText("00");
                                quadradosMapa[pos].setBackground(mapaCores.get("00"));
                            });
                        }
                    }
                    
                    // Preenche apenas as posições correspondentes aos bytes lidos
                    int limite = Math.min(block.length, 28);
                    for (int i = 0; i < limite; i++) {
                        final int posicao = i;
                        final byte valor = block[i];
                        SwingUtilities.invokeLater(() -> {
                            atualizarQuadrado(posicao, valor);
                        });
                        valoresBytesMapa[posicao] = valor;
                    }
                    
                    targetTextArea.append(">>> Mapa atualizado com " + limite + " bytes (offset " + offset + " a " + (offset + limite - 1) + ")\n");
                }
                break;

            }

        } catch (Exception ex) {

            String ip = txtIp.getText();

            if (ip.equals("10.74.241.10")) {

                txtResultadoEstoque.append("Erro na leitura: " + ex.getMessage() + "\n\n");

            } else if (ip.equals("10.74.241.40")) {

                txtResultadoExpedicao.append("Erro na leitura: " + ex.getMessage() + "\n\n");

            }

        }
    }

    private void realizarEscrita(int db, int offset, String tipo, int tamanho) {

        try {

            String ip = txtIp.getText();
            JTextArea targetTextArea;

            // Seleciona o painel de resultado baseado no IP
            if (ip.equals("10.74.241.10")) {

                targetTextArea = txtResultadoEstoque;

            } else if (ip.equals("10.74.241.40")) {

                targetTextArea = txtResultadoExpedicao;

            } else {

                JOptionPane.showMessageDialog(this,
                        "IP não reconhecido. Use 10.74.241.10 (Estoque) ou 10.74.241.40 (Expedição)");
                return;

            }

            String valorStr = txtValorEscrita.getText();
            boolean sucesso = false;
            byte valorByte = 0;

            targetTextArea.append("\n[" + new java.util.Date() + "] Executando escrita...\n");
            targetTextArea.append("IP: " + ip + " | DB: " + db + " | Offset: " + offset + " | Tipo: " + tipo + "\n");
            targetTextArea.append("Valor a escrever: " + valorStr + "\n");

            switch (tipo) {

                case "Bit":

                    int bit = Integer.parseInt(JOptionPane.showInputDialog(this, "Número do bit (0-7):"));
                    sucesso = connector.writeBit(db, offset, bit, Boolean.parseBoolean(valorStr));
                    break;

                case "Byte":

                    valorByte = Byte.parseByte(valorStr);
                    sucesso = connector.writeByte(db, offset, valorByte);
                    break;

                case "Int":

                    sucesso = connector.writeInt(db, offset, Integer.parseInt(valorStr));
                    break;

                case "Float":

                    sucesso = connector.writeFloat(db, offset, Float.parseFloat(valorStr));
                    break;

                case "String":

                    sucesso = connector.writeString(db, offset, tamanho, valorStr);
                    break;

                case "Block":

                    byte[] block = hexStringToByteArray(valorStr);
                    sucesso = connector.writeBlock(db, offset, tamanho, block);
                    break;

            }

            targetTextArea.append(sucesso ? "Escrita realizada com sucesso!\n" : "Falha na escrita.\n");
            targetTextArea.append("----------------------------------------\n");

        } catch (Exception ex) {

            String ip = txtIp.getText();

            if (ip.equals("10.74.241.10")) {

                txtResultadoEstoque.append("Erro na escrita: " + ex.getMessage() + "\n\n");

            } else if (ip.equals("10.74.241.40")) {

                txtResultadoExpedicao.append("Erro na escrita: " + ex.getMessage() + "\n\n");

            }

        }
    }

    private void atualizarQuadrado(int posicao, byte valor) {
        if (posicao < 0 || posicao >= quadradosMapa.length) {
            return;
        }

        // Converte o valor para hexadecimal
        String hex = String.format("%02X", valor & 0xFF);
        quadradosMapa[posicao].setText(hex);

        // Define a cor baseada no valor
        if (valor == 0) {
            quadradosMapa[posicao].setBackground(mapaCores.get("00"));
        } else if (valor == 1) {
            quadradosMapa[posicao].setBackground(mapaCores.get("01"));
        } else if (valor == 2) {
            quadradosMapa[posicao].setBackground(mapaCores.get("02"));
        } else if (valor == 3) {
            quadradosMapa[posicao].setBackground(mapaCores.get("03"));
        } else {
            // Para outros valores, usa um gradiente de cinza
            int tom = Math.min(255, 200 + ((valor & 0xFF) * 10));
            quadradosMapa[posicao].setBackground(new Color(tom, tom, tom));
        }
    }

    private byte[] hexStringToByteArray(String hexString) {

        hexString = hexString.replaceAll("\\s+", "");
        int len = hexString.length();
        byte[] data = new byte[len / 2];

        for (int i = 0; i < len; i += 2) {

            data[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4)
                    + Character.digit(hexString.charAt(i + 1), 16));

        }

        return data;

    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            } catch (Exception e) {

                e.printStackTrace();

            }

            new InterfaceSmartClp().setVisible(true);

        });
    }
}   