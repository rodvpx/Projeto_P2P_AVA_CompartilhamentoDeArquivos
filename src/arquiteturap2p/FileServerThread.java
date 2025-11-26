package arquiteturap2p;

import java.io.*;
import java.net.*;

/**
 * Servidor dedicado apenas para transferência de arquivos (Data Plane)
 * Roda na porta (Porta do Chat + 1)
 */
public class FileServerThread extends Thread {
    private int port;
    private String rootPath = "."; // Diretório onde estão os arquivos (pasta atual)

    public FileServerThread(int chatPort) {
        // Usa a próxima porta disponível baseada na porta do chat
        this.port = chatPort + 1;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[SISTEMA] Servidor de Arquivos pronto na porta " + port);

            while (!Thread.currentThread().isInterrupted()) {
                // Aceita conexão de quem quer baixar
                Socket clientSocket = serverSocket.accept();

                // Cria uma thread rápida para enviar o arquivo sem travar o servidor
                new Thread(() -> handleFileTransfer(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleFileTransfer(Socket socket) {
        try (
                DataInputStream dis = new DataInputStream(socket.getInputStream());
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream())
        ) {
            // 1. Lê qual arquivo o cliente quer
            String fileName = dis.readUTF();
            File file = new File(rootPath, fileName);

            // 2. Verifica se arquivo existe
            if (file.exists() && file.isFile()) {
                dos.writeLong(file.length()); // Envia tamanho

                // 3. Envia os bytes do arquivo
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        dos.write(buffer, 0, bytesRead);
                    }
                }
                System.out.println("[UPLOAD] Arquivo enviado: " + fileName);
            } else {
                dos.writeLong(-1); // Código de erro (arquivo não existe)
            }
        } catch (IOException e) {
            System.out.println("Erro na transferência: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException e) {}
        }
    }
}