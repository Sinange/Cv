/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package cv;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.Preferences;
import javax.swing.UnsupportedLookAndFeelException;

/**
 *
 * @author USER
 */
public class CV {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws ClassNotFoundException, InstantiationException, IllegalAccessException, UnsupportedLookAndFeelException {
        // TODO code application logic here
        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
       
        new clientForm().setVisible(true);
//            Preferences p = Preferences.userRoot().node("CV");
//        clientForm.chooseFolder.setText(p.get("fn", "ChooseFolder"));
//    clientForm.CB.setSelectedIndex(p.getInt("CB", 0));
        String [] props=clientForm.loadProperties(); 
        if(props!=null){
    clientForm.chooseFolder.setText(props[0]);
    clientForm.CB.setSelectedIndex(Integer.parseInt(props[1]));
            }
        
         
            
        
    }
    
}
