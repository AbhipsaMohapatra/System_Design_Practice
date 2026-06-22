
// import java.util.ArrayList;
// import java.util.PriorityQueue;
import java.util.*;
import java.lang.*;
enum Type{
    GET_USER,EXPORT_PDF
}

class Request {
    String requestId;
    int processingTimeMs; // How long this specific request takes to execute
    Type type; // e.g., "GET_USER" (lightweight) vs "EXPORT_PDF" (heavyweight)

    public Request(String requestId, Type type, int processingTimeMs) {
        this.requestId = requestId;
        this.type = type;
        this.processingTimeMs = processingTimeMs;
    }
}

class Server {
    int servNo;
    int capacity;

    Server(int s, int c) {
        this.servNo = s;
        this.capacity = c;
    }

}

class ServerWorker implements Runnable {
    Request request;
    Server server;
    PriorityQueue<Server> QueueOfServers;

    ServerWorker(Request request, Server server, PriorityQueue<Server> qos) {
        this.request = request;
        this.server = server;
        this.QueueOfServers = qos;
    }

    @Override
    public void run() {
        try {
            System.out.println(request.requestId + " Allocated to --> server --> " + server.servNo);
            System.out.println("Stage --> Processing");
            Thread.sleep(request.processingTimeMs);
            synchronized (QueueOfServers) {
                server.capacity--;
                QueueOfServers.offer(server);
                System.out.println(request.requestId + " Completed For --> server --> " + server.servNo);
                // System.out.println("Stage --> Finished");

            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

}

class LoadBalancer {
    int noOfServers;
    PriorityQueue<Server> QueueOfServer = new PriorityQueue<>((a, b) -> a.capacity - b.capacity);

    LoadBalancer() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter the no. of machines/Servers you want to use ");

        int nServers = sc.nextInt();
        this.noOfServers = nServers;
        System.out.println("Staring to Allocate servers ");

        for (int i = 0; i < noOfServers; i++) {
            // System.out.println("Enter the capacity of server " + " " + (i + 1));
            // int capacity = sc.nextInt();
            QueueOfServer.offer(new Server(i + 1, 0));

        }
        System.out.println("Servers are ready");

    }

    public void startSimulation(int maxRequests) {
        Thread th = new Thread(() -> {
            try {
                int requests = maxRequests;
                while (requests > 0) {
                    Server curr;
                    String reqId = ("ReqId"+(int)(Math.random()*5+1));
                    Request r = new Request(reqId,Type.values()[(int)(Math.random()*2)], (int)(Math.random()*4000+100));
                    synchronized (reqId) {

                        while (QueueOfServer.isEmpty()) {
                            Thread.sleep(10);
                        }

                        curr = QueueOfServer.poll();
                        curr.capacity++;

                    }
                    ServerWorker worker = new ServerWorker(r, curr, QueueOfServer);
                    Thread worker_thread = new Thread(worker);
                    worker_thread.start();

                    requests--;
                    Thread.sleep(300);

                }

            } catch (Exception e) {
                System.out.println(e.getMessage());

            }

        });
        th.start();

    }

    public static void main(String[] args) {
        LoadBalancer lb = new LoadBalancer();
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter the maximum requests you want to accept");
        int n_requests = sc.nextInt();
        lb.startSimulation(n_requests);




        // Creating a mock stream of 3 requests
        // List<Request> mockRequests = new ArrayList<>();
        // mockRequests.add(new Request("REQ-1", "GET", 6000));
        // mockRequests.add(new Request("REQ-2", "POST", 1500));
        // mockRequests.add(new Request("REQ-3", "GET", 4000));
        // mockRequests.add(new Request("REQ-4", "GET", 3000));
        // mockRequests.add(new Request("REQ-5", "GET", 2000));
        // mockRequests.add(new Request("REQ-6", "GET", 4000));

        // lb.startSimulation(mockRequests);
    }
}