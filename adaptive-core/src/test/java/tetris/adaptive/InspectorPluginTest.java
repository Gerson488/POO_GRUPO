package tetris.adaptive;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class InspectorPluginTest {
 static class Ejemplo { private int valor=7; public int duplicar(int n){return n*2;} }
 @Test void inspeccionaCamposYMetodos(){var datos=InspectorPlugin.describir(Ejemplo.class);assertTrue(datos.stream().anyMatch(x->x.contains("valor")));assertTrue(datos.stream().anyMatch(x->x.contains("duplicar")));}
 @Test void invocaMetodoPorReflection()throws Exception{assertEquals(10,InspectorPlugin.invocar(new Ejemplo(),"duplicar",new Class<?>[]{int.class},5));}
}
