package app;

import controller.AlumnoController;
import views.VentanaHome;
import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.UIManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

//    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaHome.class.getName());

    private static final Logger log= LoggerFactory.getLogger(Main.class);
    
    public static void main(String args[]) {
        
        UIManager.put("Button.arc", 999);
        UIManager.put("Button.innerFocusWidth", 1);
        FlatIntelliJLaf.setup();
        
        log.info("Iniciando Aplicaion");
//        /* Create and display the form */
//        java.awt.EventQueue.invokeLater(() -> new VentanaHome().setVisible(true));
        java.awt.EventQueue.invokeLater(()
                -> {
            AlumnoController controller = new AlumnoController();
            new VentanaHome(controller).setVisible(true);
        });
    }

}
