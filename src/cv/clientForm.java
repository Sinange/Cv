/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package cv;

import com.sun.javafx.scene.layout.region.BorderStrokeStyleSequenceConverter;
import java.awt.AWTException;
import java.awt.Desktop;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.prefs.Preferences;
import javafx.scene.input.KeyCode;
import javax.accessibility.AccessibleContext;
import javax.management.Notification;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.ListModel;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileSystemView;
import javax.swing.text.Utilities;
import org.omg.CORBA.Environment;

/**
 *
 * @author USER
 */
public class clientForm extends javax.swing.JFrame {
File []selectedFile;
File folder;
JFileChooser chooser ,chooser1;
 Preferences p=Preferences.userRoot().node("CV");
 Socket socket,s;
 String savedFolder;
     DataInputStream dataInputStream;
      DataOutputStream dataOutputStream;
      FileOutputStream fileOutputStream;
     String fn="";
     String msg,msString;
      String gatewayAddress ;
      long filesize;
        int numFiles;
      FileInputStream fileInputStream;
      ArrayList<Model>arrayList=new ArrayList<>();
      DefaultListModel<Model> listModel=new DefaultListModel<>();
      clientForm cForm;

    /**
     * Creates new form clientForm
     * 
     */
      public class Fshare extends SwingWorker<File, String>{

        @Override
        protected File doInBackground() {
                try{
                           
                                 dataOutputStream.writeInt(selectedFile.length);
                               for (File f: selectedFile) {
                                  dataOutputStream.writeLong(f.length());
                                    dataOutputStream.writeUTF(f.getName());
                                                    dataOutputStream.flush();
                                     fileInputStream=new FileInputStream(f);      
                                         int bytI=0;
                                         byte[]buf=new byte[65536];
                                         long bytesRead=0;
                                         while ((bytI=fileInputStream.read(buf))!=-1) {
                                             int progres=(int)((bytesRead*100)/f.length());
                                             progressBar.setValue(progres);
                                             dataOutputStream.write(buf,0,bytI);
                                                dataOutputStream.flush();
                                                bytesRead+=bytI;
                                         }
                                         
                                         fileInputStream.close();
                                      
                               }
                               dataOutputStream.flush();
                          JOptionPane.showMessageDialog(jList1, "files have been sent");
                                     } catch (IOException ex) {
                                      JOptionPane.showMessageDialog(jList1, " Error sending Files");
                                        }
                                    return null;


 
            
        }
        
      }
      
 
       public class Freceiver extends SwingWorker<File, String>{

        @Override
        protected File doInBackground()  {
             try {
                   
                        numFiles=dataInputStream.readInt();
                         for (int i = 0; i < numFiles; i++) {
                             filesize=dataInputStream.readLong();
                            fn=dataInputStream.readUTF();
                            String[] loaded = loadProperties();
                             final File  nw = new File(loaded[0]+ File.separator,fn); 
                                if (nw.exists()) { 
                                    Random r = new Random(); 
                                    String name=fn.substring(0, fn.lastIndexOf("."));
                                    String exte=fn.substring(fn.lastIndexOf("."));
                                    String filename=name+String.valueOf(r.nextInt(10)+exte);
                                    File renamed = new File(loaded[0],filename); 
                                    nw.renameTo(renamed); 
                                } 
                              fileOutputStream=new FileOutputStream(nw);
                              
                              SimpleDateFormat simpleDateFormat=new SimpleDateFormat("HH:mm.a");
                              arrayList.add(new Model(fn,loaded[0],simpleDateFormat.format(new Date()),false));
                              refreshList();
                  
                         int  bytes=0;
                         byte[] bs=new byte[65536];
                         long bytesRead=0;
                        
                       while (bytesRead<filesize&&(bytes=dataInputStream.read(bs,0,(int)Math.min(bs.length, filesize-bytesRead)))!=-1) {
                             int progres=(int)((bytesRead*100)/filesize);
                             progressBar.setValue(progres);
                           fileOutputStream.write(bs,0,bytes);
                            bytesRead+=bytes;
                       }
                       fileOutputStream.flush();
                       fileOutputStream.close();
                         }
                                         
                         JOptionPane.showMessageDialog(jList1, "file have been received");
                       
                           } catch (IOException ex) {
                          JOptionPane.showMessageDialog(jList1, "Error receiving the Files"+ex.getMessage());
                
                           }
                            
            
            
          return  null;
        }


        

   }
    public class Cfame extends Thread{
        private String currentTime;
        private SimpleDateFormat simpleDateFormat;
        private String ss="";
               @Override
        public void run() {
            try {
                super.run(); //To change body of generated methods, choose Tools | Templates.
                Process process = Runtime.getRuntime().exec("netstat -r");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                         
                String line;
         
            while ((line = reader.readLine()) != null) {
                if (line.contains("0.0.0.0")) {
                    // Extract the gateway address from the line
                   // String[] parts = line.trim().split("\\s+");
                    String [] parts =line.trim().split("\\s+");
                    if (CB.getSelectedIndex()==0) {
                           gatewayAddress = parts[2]; 
                    caption.setText(gatewayAddress);
                      setProperties("CB","0" );
//                          p.putInt("CB", 0);
                    }else if(CB.getSelectedIndex()==1){
                        gatewayAddress = parts[1]; 
                        caption.setText(gatewayAddress);
//                            p.putInt("CB", 1);
                        setProperties("CB","1" );
                                        
                    }else{
                         gatewayAddress = parts[3]; 
                        caption.setText(gatewayAddress);
//                            p.putInt("CB", 1);
                        setProperties("CB","2" );
                    }
                    break;
                }
            }
                    reader.close();
                 
                            s=new Socket(gatewayAddress,Integer.parseInt(port.getText().toString().trim()));
                            status.setText("connected");
                               dataOutputStream= new DataOutputStream(s.getOutputStream());
                          dataInputStream= new DataInputStream(s.getInputStream());
                          
           
            } catch (IOException ex) {
                     status.setText("failed");
            }
        }
        
        
         
    }
 public  static  String[] loadProperties(){   
String folders="chooseFolders";
  String selectedIndex="0";
     Properties props=new Properties();
     File file=new File(System.getProperty("user.home"),"cv/pref.properties");
     if (file.getParentFile()!=null) {
         file.getParentFile().mkdirs();
         
     }
     if(file.exists()){
          try{ 
        FileInputStream fis=new FileInputStream(file);
        props.load(fis);
       selectedIndex= props.getProperty("CB","0");
     folders=  props.getProperty("folder","chooseFolders");
       fis.close();
     } catch (IOException ex){ 
       System.out.println(ex); 
        }
     
     }
 return new String[]{folders,selectedIndex};
   } 

  
 

    public void setProperties(String key ,String value ){
    try {
         Properties props=new Properties();
     File file=new File(System.getProperty("user.home"),"cv/pref.properties");
       file.getParentFile().mkdirs();
     if(file.exists()){
        FileInputStream fis=new FileInputStream(file);
        props.load(fis);
       fis.close();
     }
        props.setProperty(key, value);
       FileOutputStream fos = new FileOutputStream(file);
        props.store(fos,"CV Settings");
        fos.close();
        System.out.println("Saved to:"+file.getAbsolutePath());
       props.setProperty(key,value);
    } catch (IOException ex){ 
       System.out.println(ex); 
    }
 
}
    public clientForm() {
        initComponents();
               
              jList1.setModel(listModel);
              jList1.addMouseListener(new MouseAdapter() {
              @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                if (jList1.getSelectedValue()!=null) {
//                     if(e.getClickCount()==1){ 
//                    Model model=(Model) jList1.getSelectedValue();
//                    JOptionPane.showMessageDialog(jList1, model.getFilename()+"\n"+model.getDate()+"\n");
//                     } else 
                    if(e.getClickCount()==2){
                      Model model=(Model) jList1.getSelectedValue();
                    try {
                        Desktop.getDesktop().open(new File(model.getFolder(),model.getFilename()));
                    } catch (IOException ex) {
                           JOptionPane.showMessageDialog(rootPane,"Cant open File"+ex.getMessage());
                    }
                }
                }
            }
                  
                  
});
              
              try{
              setIconImage(new ImageIcon(getClass().getResource("logo.jpg")).getImage());
              
              }catch (Exception ex) {
                  System.out.println("icon not found");
            
        }
              author.setText("Made by Sinange Brian @"+new SimpleDateFormat("yyyy").format(new Date()));
            send.addActionListener(new ActionListener() {
                 @Override
                 public void actionPerformed(ActionEvent e) {
                    new Fshare().execute();
                     }
            });
                receivefiles.addActionListener(new ActionListener() {
                 @Override
                 public void actionPerformed(ActionEvent e) {                  
                    new Freceiver().execute();
                 }
             });
//          

                    pickfiles.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        chooser=new JFileChooser();
                        chooser.setMultiSelectionEnabled(true);
                        int fi= chooser.showOpenDialog(getContentPane());
                        if (fi==JFileChooser.APPROVE_OPTION) {
                            selectedFile=chooser.getSelectedFiles();
                            
                            for (File file : selectedFile) {
                                 SimpleDateFormat simpleDateFormat=new SimpleDateFormat("HH:mm.a");
                              arrayList.add(new Model(file.getName(),file.getParent(),simpleDateFormat.format(new Date()),false));
                              refreshList();
//                                  ta.append("\n"+file.getName());
                            }
                          
                            
                            
                        }
                    }
                });
                    if (!SystemTray.isSupported()) 
                    return;
                        
            try {
                SystemTray systemTray=SystemTray.getSystemTray();
                Image image=getToolkit().createImage(getClass().getResource("ico.jpg"));
                PopupMenu popMenu=new PopupMenu();
                MenuItem menuItem=new MenuItem("Open");
                MenuItem menuItem1=new MenuItem("Exit");
                
                menuItem.addActionListener(new ActionListener() {
                    
                    @Override
                    public void actionPerformed(ActionEvent e) {
                                setVisible(true);
                            
                     
                    }
                });
                menuItem1.addActionListener(new ActionListener() {
                    
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        System.exit(0);
                    }
                });
                popMenu.add(menuItem);
                popMenu.addSeparator();
                popMenu.add(menuItem1);
                TrayIcon trayIcon=new TrayIcon(image,"SinangeFT",popMenu);
                trayIcon.setImageAutoSize(true);
                trayIcon.addActionListener(new ActionListener() {
                    
                    @Override
                    public void actionPerformed(ActionEvent e) {
                       setVisible(true);
                    }
                      
                });
                systemTray.add(trayIcon);
                setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
            } catch (AWTException ex) {
              ex.printStackTrace();
                 setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            }
                    
            
                    
    
    }


    public void refreshList() {
        listModel.clear();
        for(Model model:arrayList){
            listModel.addElement(model);
        }
    }

    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        status = new javax.swing.JLabel();
        connect = new javax.swing.JButton();
        receivefiles = new javax.swing.JButton();
        pickfiles = new javax.swing.JButton();
        send = new javax.swing.JButton();
        message = new javax.swing.JLabel();
        caption = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        progressBar = new javax.swing.JProgressBar();
        chooseFolder = new javax.swing.JButton();
        CB = new javax.swing.JComboBox();
        port = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList();
        author = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        help = new javax.swing.JMenu();
        exit = new javax.swing.JMenu();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sinange File Transfer");
        setIconImages(null);
        setMinimumSize(new java.awt.Dimension(480, 480));
        setResizable(false);

        status.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        status.setText("status");

        connect.setFont(new java.awt.Font("Tahoma", 3, 11)); // NOI18N
        connect.setText("connect");
        connect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                connectActionPerformed(evt);
            }
        });

        receivefiles.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        receivefiles.setText("receiveFiles");

        pickfiles.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        pickfiles.setText("pickfiles");

        send.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        send.setText("send");

        message.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        message.setText("ip");

        caption.setEditable(false);
        caption.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N

        jLabel1.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        jLabel1.setText("File Transfer");

        progressBar.setBackground(new java.awt.Color(51, 255, 0));
        progressBar.setForeground(new java.awt.Color(0, 255, 0));
        progressBar.setAutoscrolls(true);
        progressBar.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        progressBar.setStringPainted(true);

        chooseFolder.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        chooseFolder.setText("ChooseFolder");
        chooseFolder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseFolderActionPerformed(evt);
            }
        });

        CB.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        CB.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Windows Gateway", "Linux Gateway", "ServerIp" }));

        port.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        port.setText("3000");

        jLabel3.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        jLabel3.setText("port");

        jList1.setToolTipText("");
        jScrollPane2.setViewportView(jList1);

        author.setFont(new java.awt.Font("Tahoma", 3, 14)); // NOI18N
        author.setText("Software");

        help.setText("Help");
        help.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                helpMousePressed(evt);
            }
        });
        jMenuBar1.add(help);

        exit.setText("Exit");
        exit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                exitMousePressed(evt);
            }
        });
        jMenuBar1.add(exit);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(81, Short.MAX_VALUE)
                .addComponent(CB, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(84, 84, 84)
                .addComponent(message, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(46, 46, 46)
                .addComponent(caption, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(39, 39, 39))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(progressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 673, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addComponent(pickfiles)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(chooseFolder, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                .addComponent(connect)
                                .addGap(121, 121, 121)
                                .addComponent(status, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(port, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(author, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(55, 55, 55)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(receivefiles, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(send, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(46, 46, 46))))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(168, 168, 168)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 742, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(caption, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(message)
                    .addComponent(CB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(progressBar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(status, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(connect)
                    .addComponent(send)
                    .addComponent(port, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(receivefiles)
                    .addComponent(pickfiles)
                    .addComponent(chooseFolder))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(author, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void connectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_connectActionPerformed
        // TODO add your handling code here:
        new Cfame().start();
    }//GEN-LAST:event_connectActionPerformed

    private void chooseFolderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chooseFolderActionPerformed
        // TODO add your handling code here:
          chooser1=new JFileChooser(FileSystemView.getFileSystemView().getHomeDirectory());
                      chooser1.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                     int showSaveDialog = chooser1.showSaveDialog(getContentPane());
                         if (showSaveDialog==JFileChooser.APPROVE_OPTION) {
                             folder=chooser1.getSelectedFile();
                             savedFolder=folder.getAbsolutePath();
//                                          p.put("fn", savedFolder);
                              setProperties("folder", savedFolder);
                      }
                          String [] load=loadProperties();
                         chooseFolder.setText(load[0] );
    }//GEN-LAST:event_chooseFolderActionPerformed

    private void exitMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_exitMousePressed
        System.exit(0);
        // TODO add your handling code here:
    }//GEN-LAST:event_exitMousePressed

    private void helpMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_helpMousePressed
        // TODO add your handling code here:
        new help().setVisible(true);
    }//GEN-LAST:event_helpMousePressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(clientForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(clientForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(clientForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(clientForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new clientForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    public static javax.swing.JComboBox CB;
    private javax.swing.JLabel author;
    private javax.swing.JTextField caption;
    public static javax.swing.JButton chooseFolder;
    private javax.swing.JButton connect;
    private javax.swing.JMenu exit;
    private javax.swing.JMenu help;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JList jList1;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel message;
    private javax.swing.JButton pickfiles;
    private javax.swing.JTextField port;
    private javax.swing.JProgressBar progressBar;
    private javax.swing.JButton receivefiles;
    private javax.swing.JButton send;
    private static javax.swing.JLabel status;
    // End of variables declaration//GEN-END:variables
}
