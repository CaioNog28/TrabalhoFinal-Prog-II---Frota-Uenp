package br.uenp.frota.dao;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import com.google.gson.*;
import org.bson.conversions.Bson;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO Genérica para persistência em MongoDB
 * Implementa programação genérica e reutilização de código
 * @param <T> Tipo do objeto a ser persistido
 */
public class Dao<T> {

    private final Class<T> classe;
    private final MongoClient client;
    private final MongoDatabase db;

    // ✅ Gson configurado para serializar e desserializar LocalDateTime corretamente
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context) ->
                            new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
            )
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, typeOfT, context) ->
                            LocalDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            )
            .setPrettyPrinting()
            .create();

    public Dao(Class<T> classe) {
        this.classe = classe;
        this.client = MongoClients.create("mongodb://localhost:27017");
        this.db = client.getDatabase("veiculos");
    }

    private MongoCollection<Document> collection() {
        return db.getCollection(classe.getSimpleName().toLowerCase());
    }

    /**
     * Insere um novo objeto no banco de dados
     * @param obj Objeto a ser inserido
     */
    public void inserir(T obj) {
        try {
            Document doc = Document.parse(gson.toJson(obj));
            collection().insertOne(doc);
            System.out.println("✅ Inserido com sucesso: " + doc.toJson());
        } catch (Exception e) {
            System.err.println("❌ Erro ao inserir objeto: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lista todos os objetos da coleção
     * @return Lista de objetos
     */
    public List<T> listar() {
        List<T> lista = new ArrayList<>();
        for (Document d : collection().find()) {
            try {
                T obj = gson.fromJson(d.toJson(), classe);
                lista.add(obj);
            } catch (Exception e) {
                System.err.println("❌ Erro ao converter documento: " + e.getMessage());
            }
        }
        return lista;
    }

    /**
     * Busca um objeto por campo e valor
     * @param campo Nome do campo
     * @param valor Valor a ser buscado
     * @return Objeto encontrado ou null
     */
    public T buscar(String campo, String valor) {
        try {
            Document d = collection().find(Filters.eq(campo, valor)).first();
            return d != null ? gson.fromJson(d.toJson(), classe) : null;
        } catch (Exception e) {
            System.err.println("❌ Erro ao buscar objeto: " + e.getMessage());
            return null;
        }
    }

    /**
     * Atualiza um objeto no banco de dados
     * @param campo Campo usado como filtro
     * @param valor Valor do campo
     * @param novoObj Novo objeto com os dados atualizados
     */
    public void atualizar(String campo, String valor, T novoObj) {
        try {
            Bson filtro = Filters.eq(campo, valor);
            collection().replaceOne(filtro, Document.parse(gson.toJson(novoObj)));
            System.out.println("🔄 Atualizado com sucesso: " + valor);
        } catch (Exception e) {
            System.err.println("❌ Erro ao atualizar objeto: " + e.getMessage());
        }
    }

    /**
     * Deleta um objeto do banco de dados
     * @param campo Campo usado como filtro
     * @param valor Valor do campo
     */
    public void deletar(String campo, String valor) {
        try {
            collection().deleteOne(Filters.eq(campo, valor));
            System.out.println("🗑️ Deletado com sucesso: " + valor);
        } catch (Exception e) {
            System.err.println("❌ Erro ao deletar objeto: " + e.getMessage());
        }
    }
}
