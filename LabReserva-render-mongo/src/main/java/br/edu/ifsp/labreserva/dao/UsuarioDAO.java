package br.edu.ifsp.labreserva.dao;
import org.bson.Document; import br.edu.ifsp.labreserva.mongo.MongoStore.Context; import br.edu.ifsp.labreserva.model.Model.*; import static br.edu.ifsp.labreserva.mongo.MongoStore.id; import static com.mongodb.client.model.Filters.*;
public final class UsuarioDAO {
 public Usuario porEmail(Context c,String email){var d=c.first("usuarios",eq("email",email.toLowerCase(java.util.Locale.ROOT)));return d==null?null:new Usuario(id(d,"_id"),d.getString("nome"),d.getString("email"),d.getString("senha_hash"),Perfil.valueOf(d.getString("perfil")));}
 public void bloquear(Context c,long id){if(c.first("usuarios",eq("_id",id))==null)throw new IllegalStateException("Usuário da sessão não existe");}
 public Usuario inserir(Context c,Usuario u){long id=c.next("usuarios");c.insert("usuarios",new Document("_id",id).append("nome",u.nome()).append("email",u.email().toLowerCase(java.util.Locale.ROOT)).append("senha_hash",u.senhaHash()).append("perfil",u.perfil().name()));return new Usuario(id,u.nome(),u.email(),u.senhaHash(),u.perfil());}
}
