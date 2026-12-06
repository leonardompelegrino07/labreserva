package br.edu.ifsp.labreserva.mongo;
import java.time.*; import java.security.*; import javax.crypto.*; import javax.crypto.spec.*; import java.util.*; import org.bson.Document; import br.edu.ifsp.labreserva.dao.*; import br.edu.ifsp.labreserva.model.Model.*; import static com.mongodb.client.model.Filters.*;
public final class Seed {
 public static void inicializar(MongoStore store){store.run(true,c->{if(c.first("controle",eq("_id","seed-v1"))!=null)return null;String password=System.getenv("LABRESERVA_SEED_PASSWORD");if(password==null||password.length()<12)throw new IllegalStateException("Defina LABRESERVA_SEED_PASSWORD com pelo menos 12 caracteres");if(c.first("usuarios",new Document())!=null||c.first("laboratorios",new Document())!=null||c.first("reservas",new Document())!=null)throw new IllegalStateException("Banco não vazio sem marcador seed-v1; use um banco exclusivo");var labs=new LaboratorioDAO();var users=new UsuarioDAO();var rs=new ReservaDAO();var segunda=LocalDate.now(ZoneId.of("America/Sao_Paulo")).with(java.time.DayOfWeek.MONDAY);
 labs.salvar(c,new Laboratorio(0,"LAB01","Programação",30,"Computadores",true));
 labs.salvar(c,new Laboratorio(0,"LAB02","Redes",24,"Switches e roteadores",true));
 labs.salvar(c,new Laboratorio(0,"LAB03","Multimídia",20,"Projetor",true));
 labs.salvar(c,new Laboratorio(0,"LAB04","Manutenção",16,"Bancadas",false));
 users.inserir(c,new Usuario(0,"Administrador","admin@labreserva.test",hash(password),Perfil.ADMIN));
 users.inserir(c,new Usuario(0,"Professora Ana","ana@labreserva.test",hash(password),Perfil.PROFESSOR));
 users.inserir(c,new Usuario(0,"Professor Bruno","bruno@labreserva.test",hash(password),Perfil.PROFESSOR));
 users.inserir(c,new Usuario(0,"Aluna Carla","carla@labreserva.test",hash(password),Perfil.ALUNO));
 users.inserir(c,new Usuario(0,"Aluno Daniel","daniel@labreserva.test",hash(password),Perfil.ALUNO));
 users.inserir(c,new Usuario(0,"Aluna Elisa","elisa@labreserva.test",hash(password),Perfil.ALUNO));
 rs.inserir(c,new Reserva(0,4,new Pedido(1,segunda.plusDays(-7),LocalTime.parse("09:00"),LocalTime.parse("10:00"),12,"Exercicios de Java"),Status.CONFIRMADA,null));
 rs.inserir(c,new Reserva(0,5,new Pedido(1,segunda.plusDays(-7),LocalTime.parse("10:00"),LocalTime.parse("11:00"),8,"Pratica de laboratorio"),Status.RECUSADA,null));
 rs.inserir(c,new Reserva(0,6,new Pedido(2,segunda.plusDays(-7),LocalTime.parse("11:00"),LocalTime.parse("12:00"),6,"Pratica de redes"),Status.CANCELADA,null));
 rs.inserir(c,new Reserva(0,5,new Pedido(2,segunda.plusDays(-7),LocalTime.parse("12:00"),LocalTime.parse("13:00"),8,"Pedido antigo"),Status.PENDENTE,null));
 rs.inserir(c,new Reserva(0,4,new Pedido(1,segunda.plusDays(+7),LocalTime.parse("09:00"),LocalTime.parse("10:00"),12,"Aula de desenvolvimento"),Status.PENDENTE,null));
 rs.inserir(c,new Reserva(0,2,new Pedido(2,segunda.plusDays(+7),LocalTime.parse("10:00"),LocalTime.parse("12:00"),15,"Aula de redes"),Status.CONFIRMADA,null));
 rs.inserir(c,new Reserva(0,5,new Pedido(3,segunda.plusDays(+8),LocalTime.parse("11:00"),LocalTime.parse("12:00"),6,"Edicao de video"),Status.RECUSADA,null));
 rs.inserir(c,new Reserva(0,6,new Pedido(3,segunda.plusDays(+9),LocalTime.parse("12:00"),LocalTime.parse("13:00"),7,"Teste de projetor"),Status.CANCELADA,null));
 c.insert("controle",new Document("_id","seed-v1"));return null;});}
 private static String hash(String password){try{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);var spec=new PBEKeySpec(password.toCharArray(),salt,210000,256);try{return HexFormat.of().formatHex(salt)+":"+HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());}finally{spec.clearPassword();}}catch(GeneralSecurityException e){throw new IllegalStateException(e);}}
}
