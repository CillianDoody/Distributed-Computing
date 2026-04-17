package Client;

import java.io.*;

/**
 * This module contains the presentaton logic of an Echo Client.
 * @author M. L. Liu edited by Cillian Doody
 */
public class EchoClient2 {
   static final String endMessage = ".";
   public static void main(String[] args) {
      InputStreamReader is = new InputStreamReader(System.in);
      BufferedReader br = new BufferedReader(is);
      try {
         System.out.println("Welcome to the Echo client.\n" +
            "What is the name of the server host?");
         String hostName = br.readLine();
         if (hostName.length() == 0) // if user did not enter a name
            hostName = "localhost";  //   use the default host name
         System.out.println("What is the port number of the server host?");
         String portNum = br.readLine();
         if (portNum.length() == 0)
            portNum = "7";          // default port number
         EchoClientHelper2 helper = 
            new EchoClientHelper2(hostName, portNum);
         boolean done = false;
         String message, echo;
         boolean loggedIn = false;
         String user = "";

         while (!done) {
            System.out.println("Main Menu" +
                    "\n 1. Login" +
                    "\n 2. Send message" +
                    "\n 3. Download message by id" +
                    "\n 4. Download all messages" +
                    "\n 5. Logout and exit");
            String option = br.readLine();

             switch (option) {
                case "1": {
                   System.out.println("Enter username: ");
                   String username = br.readLine();
                   System.out.println("Enter password: ");
                   String password = br.readLine();

                   String response = helper.getEcho("login|" + username + "|" + password);

                   System.out.println("Server: " + response);

                   if(response.startsWith("LoggedIn")){
                      loggedIn = true;
                      user = username;
                   }
                   break;
                }
                case "2": {
                   if(!loggedIn){
                      System.out.println("You are not logged in, please log in to use this feature.");

                      break;
                   }

                   System.out.println("Enter your message: ");
                   message = br.readLine();

                   String response = helper.getEcho("upload|" + message);
                   System.out.println("Server: " + response);
                   break;
                }
                case "3": {
                   if(!loggedIn){
                      System.out.println("You are not logged in, please log in to use this feature.");

                      break;
                   }

                   System.out.println("Enter the id of the message you wish to download (0 for oldest): ");
                   String index = br.readLine().trim();

                   String response = helper.getEcho("downloadmessage-" + index);
                   if(response.startsWith("DownloadMessage:")){
                      System.out.println("Message retrieved: " + response.substring("DownloadMessage:".length()));
                   }else{
                      System.out.println("Server: " + response);
                   }
                   break;
                }
                case "4": {
                   if(!loggedIn){
                      System.out.println("You are not logged in, please log in to use this feature.");

                      break;
                   }

                   String response = helper.getEcho("downloadall");

                   if(response.equals("DownloadAll:NoMessagesAvailable")){
                      System.out.println("There are no messages stored");

                   } else if (response.startsWith("DownloadAll")){
                      String[] messages = response.substring("DownloadAll:".length()).split(";");
                      System.out.println("All messages");

                      for(int i = 0; i<messages.length; i++){
                         System.out.println("[" + i + "]" + messages[i]);
                      }
                   }else {
                      System.out.println("Server: " + response);
                   }
                   break;
                }
                case "5": {
                   if(!loggedIn){
                      System.out.println("No login detected continuing to exit.");

                      helper.done();
                      done = true;
                      System.out.println("Exiting Server");
                      break;
                   }
                   else{
                      System.out.println("Logging out of " + user + ".");
                      String response = helper.getEcho("logout-" + user + "-bye");
                      System.out.println("Server: " + response);

                      helper.done();
                      done = true;
                      System.out.println("Exiting Server");
                      break;
                   }
                }
                default: {
                   System.out.println("Invalid option!");
                }
             }
          } // end while
      } // end try  
      catch (Exception ex) {
         ex.printStackTrace( );
      } //end catch
   } //end main
} // end class
