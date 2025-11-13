/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package br.ba.fvc.sispassagens;

import br.ba.fvc.sispassagens.telas.TelaLogin;
import br.ba.fvc.sispassagens.telas.Principal;

/**
 *
 * @author Antonino
 */
public class SisPassagens {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(SisPassagens.class.getName());

    public static void main(String[] args) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

       TelaLogin tLogin = new TelaLogin();
       tLogin.setVisible(true);
    }
}
