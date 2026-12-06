package br.edu.ifsp.labreserva.dao;
import java.util.*; import org.bson.Document; import br.edu.ifsp.labreserva.mongo.MongoStore.Context; import br.edu.ifsp.labreserva.model.Model.Laboratorio; import static com.mongodb.client.model.Filters.*; import static com.mongodb.client.model.Sorts.*; import static com.mongodb.client.model.Updates.*; import static br.edu.ifsp.labreserva.mongo.MongoStore.id;
public final class LaboratorioDAO {
 static Laboratorio ler(Document d){return d==null?null:new Laboratorio(id(d,"_id"),d.getString("codigo"),d.getString("nome"),d.getInteger("capacidade"),d.getString("recursos"),d.getBoolean("ativo"));}
 public Laboratorio porId(Context c,long id,boolean bloquear){return ler(c.first("laboratorios",eq("_id",id)));}
 public List<Laboratorio> todos(Context c){return c.find("laboratorios",new Document(),ascending("codigo")).stream().map(LaboratorioDAO::ler).toList();}
 public Laboratorio salvar(Context c,Laboratorio l){long id=l.id()==0?c.next("laboratorios"):l.id(); if(l.id()==0)c.insert("laboratorios",new Document("_id",id).append("codigo",l.codigo()).append("nome",l.nome()).append("capacidade",l.capacidade()).append("recursos",l.recursos()).append("ativo",l.ativo()));else c.update("laboratorios",eq("_id",id),combine(set("codigo",l.codigo()),set("nome",l.nome()),set("capacidade",l.capacidade()),set("recursos",l.recursos()),set("ativo",l.ativo())));return new Laboratorio(id,l.codigo(),l.nome(),l.capacidade(),l.recursos(),l.ativo());}
}
