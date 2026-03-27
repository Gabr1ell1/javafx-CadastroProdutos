package com.mycompany.cadastroprodutofx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class CadastroProdutoFX extends Application {

  @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
           getClass().getResource("/com/mycompany/cadastroprodutofx/produto.fxml")
        );
        Scene scene = new Scene(loader.load());

        stage.setTitle("Cadastro de Produtos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
/*exec.vmArgs=
exec.args=${exec.vmArgs} -classpath %classpath ${exec.mainClass} ${exec.appArgs}
exec.appArgs=
exec.mainClass=${packageClassName}
exec.executable=java*/