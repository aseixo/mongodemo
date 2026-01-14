import com.mongodb.client.*;
import org.bson.Document;

import java.util.Arrays;
import java.util.logging.Logger;

public class MongoTestApp {

    private static final Logger logger = Logger.getLogger(MongoTestApp.class.getName());
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
//   private static final String CONNECTION_STRING = "mongodb://localhost:27017/"
//            + "?authSource=admin"
//            + "&authMechanism=SCRAM-SHA-256"
//            + "&retryWrites=true"
//            + "&w=majority";

    public static void main(String[] args) throws Exception {
        //String uri = "mongodb://localhost:27017/";


        populateMonngoDB();
        try (MongoClient mongoClient = MongoClients.create(CONNECTION_STRING)) {
            MongoIterable<String> databases =  mongoClient.listDatabaseNames();
            for (String dbName : databases)
                logger.info(" - " + dbName);
        } catch (Exception e ){
            logger.severe("Erro conexión a mongodb en " +  CONNECTION_STRING);
            throw new Exception("erro mongo db");
        }
    }

    private static void populateMonngoDB() {
        // String uri = "mongodb://localhost:27017";
        String uri = "mongodb://admin:123@localhost:27017";
        uri = CONNECTION_STRING;

        try (MongoClient mongoClient = MongoClients.create(uri)) {
            // 1. Conectar ou crear a base de datos
            MongoDatabase database = mongoClient.getDatabase("probaDB");

            // 2. Obter ou crear a colección
            MongoCollection<Document> collection = database.getCollection("usuarios");

            // 3. Crear documentos de proba (formato BSON/JSON)
            Document doc1 = new Document("nome", "María")
                    .append("idade", 60)
                    .append("cidade", "Compostela");

            Document doc2 = new Document("nome", "Emilio")
                    .append("idade", 63)
                    .append("cidade", "Lugo");

            // 4. Inserir os documentos
            System.out.println("Inserindo documentos en MongoDB...");
            collection.insertMany(Arrays.asList(doc1, doc2));

            // 5. Verificar cantos documentos hai agora
            long conta = collection.countDocuments();
            System.out.println("Éxito! Total de documentos na colección 'usuarios': " + conta);

            // 6. Amosar un de proba
            Document encontrado = collection.find().first();
            if (encontrado != null) encontrado.toJson();


            FindIterable findIterable = collection.find();
            try (MongoCursor<Document> cursor = findIterable.iterator()){
                while(cursor.hasNext()){
                    System.out.println(cursor.next().toJson());
                }

            }
            catch (Exception e){
                e.getStackTrace();
            }

        } catch (Exception e) {
            System.err.println("Erro na operación: " + e.getMessage());
        }
    }

}
