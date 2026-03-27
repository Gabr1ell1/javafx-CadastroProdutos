package com.mycompany.cadastroprodutofx;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;


public class ProdutoController {
    @FXML private TextField txtNome;
    @FXML private TextField txtPreco;
    @FXML private TextField txtCategoria;
    @FXML private TextField txtPesq;
    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, String> colNome;
    @FXML private TableColumn<Produto, Double> colPreco;
    @FXML private TableColumn<Produto, String> colCategoria;

    private ObservableList<Produto> listaProdutos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        System.out.println("===== CONECTADO -- ATUAL =======");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colPreco.setCellValueFactory(new PropertyValueFactory<>("preco"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        tabelaProdutos.setItems(listaProdutos);
        carregarProdutos();
        
            // Lista filtrada
            FilteredList<Produto> listaFiltrada = new FilteredList<>(listaProdutos, p -> true);

            // Listener do campo de busca
            txtPesq.textProperty().addListener((obs, oldValue, newValue) -> {
                listaFiltrada.setPredicate(produto -> {

                    if (newValue == null || newValue.isEmpty()) {
                        return true;
                    }

                    String filtro = newValue.toLowerCase();

                    return produto.getNome().toLowerCase().contains(filtro);
                });
            });

            // Lista ordenada (mantém ordenação da tabela)
            SortedList<Produto> listaOrdenada = new SortedList<>(listaFiltrada);
            listaOrdenada.comparatorProperty().bind(tabelaProdutos.comparatorProperty());

            // Setar na tabela
            tabelaProdutos.setItems(listaOrdenada);
            
            tabelaProdutos.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Produto p = tabelaProdutos.getSelectionModel().getSelectedItem();

                if (p != null) {
                    txtNome.setText(p.getNome());
                    txtPreco.setText(String.valueOf(p.getPreco()));
                    txtCategoria.setText(p.getCategoria());
                }
            }
        });
    }

    @FXML
    private void salvarProduto() {
        limparErrosVisuais();

        String nome = txtNome.getText().trim();
        String precoTexto = txtPreco.getText().trim();
        String categoria = txtCategoria.getText().trim();

        if (nome.isEmpty()) {
            marcarErro(txtNome);
            mostrarAlerta("Erro de validação", "Campo obrigatório", "O nome do produto não pode ficar em branco.");
            return;
        }

        if (categoria.isEmpty()) {
            marcarErro(txtCategoria);
            mostrarAlerta("Erro de validação", "Campo obrigatório", "A categoria do produto não pode ficar em branco.");
            return;
        }

        double preco;
        try {
            preco = Double.parseDouble(precoTexto);
            if (preco <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            marcarErro(txtPreco);
            mostrarAlerta("Erro de validação", "Preço inválido", "Digite um preço numérico maior que zero.");
            return;
        }

        Produto produto = new Produto(nome, preco, categoria);
        listaProdutos.add(produto);
        salvarProdutosEmArquivo();
        limparCampos();
    }

    @FXML
    private void excluirProduto() {
        Produto produtoSelecionado = tabelaProdutos.getSelectionModel().getSelectedItem();

        if (produtoSelecionado == null) {
            mostrarAlerta("Atenção", "Nenhum item selecionado", "Selecione um produto na tabela para excluir.");
            return;
        }

        listaProdutos.remove(produtoSelecionado);
        salvarProdutosEmArquivo();
    }
    
    @FXML 
    public void editarProduto(){
        Produto produtoSelecionadoUp = tabelaProdutos.getSelectionModel().getSelectedItem();

    if (produtoSelecionadoUp == null) {
        mostrarAlerta("Atenção", "Nenhum item selecionado", "Selecione um produto na tabela para editar.");
        return;
    }

    String nome = txtNome.getText().trim();
    String precoTexto = txtPreco.getText().trim();
    String categoria = txtCategoria.getText().trim();

    double preco;

    try {
        preco = Double.parseDouble(precoTexto);
    } catch (NumberFormatException e) {
        mostrarAlerta("Erro", "Preço inválido", "Digite um valor válido.");
        return;
    }

    produtoSelecionadoUp.setNome(nome);
    produtoSelecionadoUp.setPreco(preco);
    produtoSelecionadoUp.setCategoria(categoria);

    tabelaProdutos.refresh();
    salvarProdutosEmArquivo();
    limparCampos();
    }

    private void limparCampos() {
        txtNome.clear();
        txtPreco.clear();
        txtCategoria.clear();
    }

    private void mostrarAlerta(String titulo, String cabecalho, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void marcarErro(TextField campo) {
        if (!campo.getStyleClass().contains("error-field")) {
            campo.getStyleClass().add("error-field");
        }
    }

    private void limparErrosVisuais() {
        txtNome.getStyleClass().remove("error-field");
        txtPreco.getStyleClass().remove("error-field");
        txtCategoria.getStyleClass().remove("error-field");
    }

    private void salvarProdutosEmArquivo() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("produtos.csv"))) {
            bw.write("Nome,Preco,Categoria");
            bw.newLine();

            for (Produto produto : listaProdutos) {
                bw.write(produto.getNome() + "," + produto.getPreco() + "," + produto.getCategoria());
                bw.newLine();
            }
        } catch (IOException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro de arquivo");
            alerta.setHeaderText("Falha ao salvar dados");
            alerta.setContentText("Não foi possível salvar o arquivo produtos.csv.");
            alerta.showAndWait();
        }
    }

    private void carregarProdutos() {
        listaProdutos.clear();

        try (BufferedReader br = new BufferedReader(new FileReader("produtos.csv"))) {
            String linha = br.readLine();

            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(",");

                if (dados.length == 3) {
                    String nome = dados[0];
                    double preco = Double.parseDouble(dados[1]);
                    String categoria = dados[2];

                    listaProdutos.add(new Produto(nome, preco, categoria));
                }
            }
        } catch (IOException e) {
            // Arquivo ainda não existe: situação normal na primeira execução.
        } catch (NumberFormatException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro de leitura");
            alerta.setHeaderText("Falha ao carregar dados");
            alerta.setContentText("O arquivo produtos.csv possui algum valor inválido.");
            alerta.showAndWait();
        }
    }
    
    
    @FXML
    private void sairAplicacao() {
        javafx.application.Platform.exit();
    }

}
