import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//pour la connexion 
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class miniSgbd extends Application {

    public Connection getConnection() throws SQLException{
        String url = "jdbc:mysql://localhost:3306/mon_mini_sgbd?useSSL=false&serverTimezone=UTC";        
        String user = "root";
        String password = "";
        return DriverManager.getConnection(url, user, password);
    }
 
    @Override
    public void start(Stage stage){
        HBox layout = new HBox();
        layout.setStyle("-fx-background-color: lightblue");

        VBox buttons = new VBox();
        buttons.setStyle("-fx-background-color: white");
        Button ajouter = new Button("addTable");
        Button exec = new Button("executer");
        buttons.setPadding(new Insets(30));
        buttons.setSpacing(10);
        buttons.getChildren().addAll(ajouter,exec);

       


        VBox code = new VBox();
        TextArea sqlcode = new TextArea();
        sqlcode.setPrefWidth(450);
        sqlcode.setPrefHeight(200);
        code.getChildren().add(sqlcode);

        VBox result = new VBox();
        TextArea mssg = new TextArea();
        TableView tabresult = new TableView<>();
        mssg.setPrefHeight(100);
        result.setSpacing(10);
        VBox.setMargin(mssg,new Insets(15) );
        result.getChildren().addAll(mssg,tabresult);

        layout.getChildren().addAll(buttons,code,result);
        HBox.setMargin(buttons, new Insets(10, 10, 10, 10));
        HBox.setMargin(code, new Insets(10, 10, 10, 10));

        exec.setOnAction(e -> {
            String requete = sqlcode.getText();
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {//ouvrir la cnnx
                
                if(requete.toUpperCase().startsWith("SELECT")){
                    stmt.executeQuery(requete);
                }else{
                    stmt.executeUpdate(requete);
                }
                
                mssg.setText("Succès : La table a été créée avec succès dans MySQL !");
                sqlcode.clear(); 
                
            } catch (SQLException ex) {
                mssg.setText("Erreur MySQL : " + ex.getMessage());
            }
        });

        ajouter.setOnAction(e->{

            TextInputDialog nomTable = new TextInputDialog();
            nomTable.setTitle("creation d'une nouvelle table");
            nomTable.setContentText("nom de la table");
            nomTable.showAndWait();

            TextInputDialog nbrColonne = new TextInputDialog();
            nbrColonne.setContentText("nombre de colonnes");
            nbrColonne.showAndWait();
            int nbr = Integer.parseInt(nbrColonne.getResult());

            String reqcree  ="CREATE TABLE " + nomTable + " (";

            for(int i=1;i<=nbr;i++){
                TextInputDialog nomCol = new TextInputDialog();
                nomCol.setContentText("le nom de la colonne " + i);
                nomCol.showAndWait();
                String nom = nomCol.getResult();

                TextInputDialog typeCol = new TextInputDialog();
                typeCol.setContentText("le type de la colonne " + i);
                typeCol.showAndWait();
                String type = typeCol.getResult();

                reqcree = reqcree + nom + " " + type+",";
            }
                reqcree = reqcree.substring(0, reqcree.length() - 1);
                reqcree = reqcree +  ")";
                
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {//ouvrir la cnnx
                stmt.executeUpdate(reqcree);
                
                mssg.setText("Succès : La table a été créée avec succès dans MySQL !");
                
            } catch (SQLException ex) {
                mssg.setText("Erreur MySQL : " + ex.getMessage());
            }


        });

        Scene scene = new Scene(layout,600,600);
        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args){
        launch(args);
    }
    
}


// executeUpdate → uniquement pour CREATE, INSERT, UPDATE, DELETE
// executeQuery → uniquement pour SELECT (retourne des résultats