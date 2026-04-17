package Server;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
/**
 * This module is to be used with a concurrent Echo server.
 * Its run method carries out the logic of a client session.
 * @author M. L. Liu edited by Cillian Doody
 */

class EchoServerThread implements Runnable {
   static final String endMessage = ".";
   boolean loggedIn = false;
   String user = "";
   private static List<String> messages = new ArrayList<>();

   MyStreamSocket myDataSocket;

   EchoServerThread(MyStreamSocket myDataSocket) {
      this.myDataSocket = myDataSocket;
   }
 
   public void run( ) {
      boolean done = false;
      String message;
      try {
         while (!done) {
            message = myDataSocket.receiveMessage();

            if (message == null || message.equals(endMessage)){
               done = true;
            }
            else {
               String response = handleRequest(message);
               myDataSocket.sendMessage(response);
            }
         } //end while !done


        }// end try
        catch (Exception ex) {
           System.out.println("Exception caught in thread: " + ex);
        } // end catch
   } //end run
   private String handleRequest(String message) {
      if (message.startsWith("login|")) {
         String[] parts = message.split("\\|");

         if (parts.length < 3) {
            return "Error:InvalidLoginFormat";
         }

         String username = parts[1];
         String password = parts[2];

         if (password.equals("password")) {
            loggedIn = true;
            user = username;
            return "LoggedIn:" + username;
         } else {
            return "Error:InvalidCredentials";
         }
      }

      else if (message.startsWith("upload|")) {
         if (!loggedIn) {
            return "Error:NotLoggedIn";
         }

         String content = message.substring("upload|".length());

         synchronized (messages) {
            messages.add(user + ": " + content);
         }

         return "MessageStored";
      }

      else if (message.startsWith("downloadmessage-")) {
         if (!loggedIn) {
            return "Error:NotLoggedIn";
         }

         try {
            int index = Integer.parseInt(
                    message.substring("downloadmessage-".length())
            );

            synchronized (messages) {
               if (messages.isEmpty()) {
                  return "Error:InvalidMessageID";
               }
               else {
                  return "DownloadMessage:" + messages.get(index);
               }
            }

         } catch (NumberFormatException e) {
            return "Error:InvalidIDFormat";
         }
      }

      else if (message.equals("downloadall")) {
         if (!loggedIn) {
            return "Error:NotLoggedIn";
         }

         synchronized (messages) {
            if (messages.isEmpty()) {
               return "DownloadAll:NoMessagesAvailable";
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < messages.size(); i++) {
               sb.append(messages.get(i));
               if (i != messages.size() - 1) {
                  sb.append(";");
               }
            }

            return "DownloadAll:" + sb.toString();
         }
      }

      else if (message.startsWith("logout-")) {
         loggedIn = false;
         String oldUser = user;
         user = "";

         return "LoggedOut:" + oldUser;
      }

      else {
         return "Error:UnknownCommand";
      }
   }

} //end class 
