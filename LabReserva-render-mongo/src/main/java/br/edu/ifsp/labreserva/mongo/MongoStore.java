package br.edu.ifsp.labreserva.mongo;
import com.mongodb.client.*;
import com.mongodb.*;
import com.mongodb.client.model.*;
import org.bson.Document;
import org.bson.conversions.Bson;
import java.util.*;
import java.util.function.Function;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;
public final class MongoStore implements AutoCloseable {
 private final MongoClient client; private final MongoDatabase db;
 public MongoStore(){ String uri=System.getenv("MONGODB_URI"); if(uri==null||uri.isBlank()) throw new IllegalStateException("Defina MONGODB_URI"); client=MongoClients.create(uri); db=client.getDatabase(System.getenv().getOrDefault("MONGODB_DATABASE","labreserva")); }
 public record Context(MongoDatabase db, ClientSession session){
  public MongoCollection<Document> col(String name){return db.getCollection(name);}
  public List<Document> find(String name,Bson filter,Bson sort){var q=session==null?col(name).find(filter):col(name).find(session,filter); if(sort!=null)q.sort(sort);return q.into(new ArrayList<>());}
  public Document first(String name,Bson filter){return session==null?col(name).find(filter).first():col(name).find(session,filter).first();}
  public void insert(String name,Document d){col(name).insertOne(session,d);}
  public void update(String name,Bson filter,Bson change){col(name).updateOne(session,filter,change);}
  public long next(String name){return ((Number)col("controle").findOneAndUpdate(session,eq("_id",name),inc("seq",1L),new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER)).get("seq")).longValue();}
 }
 public <T> T run(boolean write,Function<Context,T> f){ if(!write)return f.apply(new Context(db,null)); try(var session=client.startSession()){return session.withTransaction(()->{var c=new Context(db,session);c.update("controle",eq("_id","lock"),inc("version",1L));return f.apply(c);},TransactionOptions.builder().readConcern(ReadConcern.SNAPSHOT).writeConcern(WriteConcern.MAJORITY).build());}}
 public void initialize(){db.runCommand(new Document("ping",1)); for(String n:List.of("controle","usuarios","laboratorios","reservas")){if(!db.listCollectionNames().into(new ArrayList<>()).contains(n))try{db.createCollection(n);}catch(MongoCommandException e){if(e.getErrorCode()!=48)throw e;}} db.getCollection("controle").updateOne(eq("_id","lock"),setOnInsert("version",0L),new UpdateOptions().upsert(true)); db.getCollection("usuarios").createIndex(Indexes.ascending("email"),new IndexOptions().unique(true)); db.getCollection("laboratorios").createIndex(Indexes.ascending("codigo"),new IndexOptions().unique(true)); db.getCollection("reservas").createIndex(Indexes.ascending("laboratorio_id","data","status","hora_inicio","hora_fim")); db.getCollection("reservas").createIndex(Indexes.ascending("usuario_id","data","status")); }
 public void close(){client.close();}
 public static long id(Document d,String k){return ((Number)d.get(k)).longValue();}
}
