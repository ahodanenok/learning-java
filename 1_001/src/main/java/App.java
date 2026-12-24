
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

public class App {

    private static final int BYTES_PER_MEGABYTE = 1 << 20;

    private static final List<byte[]> LEAK_LIST =
        Collections.synchronizedList(new ArrayList<>());

    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String... args) throws IOException {
        HttpServer server = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 8080), 0);
        server.setExecutor(Executors.newFixedThreadPool(5));
        server.createContext("/work", App::workHandler);
        server.createContext("/alloc", App::allocHandler);
        server.createContext("/leak", App::leakHandler);
        server.createContext("/leak-clear", App::leakClearHandler);
        server.createContext("/slow", App::slowHandler);
        server.createContext("/fail", App::failHandler);
        server.createContext("/locks", App::locksHandler);
        server.start();

    }

    private static void workHandler(HttpExchange exchange) throws IOException {
        try (exchange) {
            int workMs = parseIntegerQueryParam(
                exchange.getRequestURI().getQuery(), "ms");
            if (workMs < 0) {
                exchange.sendResponseHeaders(400, -1L);
                return;
            }

            long n = 1L;
            long endTime = System.nanoTime() + workMs * 1_000_000L;
            while (true) {
                for (int i = 0; i < 50; i++) {
                    n = n * 512312516123L + 12351236341L;
                }
                if (System.nanoTime() >= endTime) {
                    break;
                }
            }

            // на будущее, если будет оптимизировать
            // exchange.getResponseHeaders().add("x-work", n);
            exchange.sendResponseHeaders(200, -1L);
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    private static void allocHandler(HttpExchange exchange) throws IOException {
        try (exchange) {
            int mb  = parseIntegerQueryParam(
                exchange.getRequestURI().getQuery(), "mb");
            if (mb < 0) {
                exchange.sendResponseHeaders(400, -1L);
                return;
            }

            byte[] bytes = new byte[mb * BYTES_PER_MEGABYTE];
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    private static void leakHandler(HttpExchange exchange) throws IOException {
        try (exchange) {
            int mb  = parseIntegerQueryParam(
                exchange.getRequestURI().getQuery(), "mb");
            if (mb < 0) {
                exchange.sendResponseHeaders(400, -1L);
                return;
            }

            LEAK_LIST.add(new byte[mb * BYTES_PER_MEGABYTE]);
            exchange.sendResponseHeaders(200, -1L);
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    private static void leakClearHandler(HttpExchange exchange) throws IOException {
        try (exchange) {
            LEAK_LIST.clear();
            exchange.sendResponseHeaders(200, -1L);
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    private static void slowHandler(HttpExchange exchange) throws IOException {
        try (exchange) {
            int ms = parseIntegerQueryParam(
                exchange.getRequestURI().getQuery(), "ms");
            if (ms < 0) {
                exchange.sendResponseHeaders(400, -1L);
                return;
            }


            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                exchange.sendResponseHeaders(503, -1L);
                return;
            }

            exchange.sendResponseHeaders(200, -1L);
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    private static void failHandler(HttpExchange exchange) {
        try (exchange) {
            throw new RuntimeException("Fail");
        }
    }

    private static void locksHandler(HttpExchange exchange) throws IOException {
        try (exchange) {
            String order = parseQueryParam(
                exchange.getRequestURI().getQuery(), "order");
            if (order == null) {
                exchange.sendResponseHeaders(400, -1L);
            } else if (order.equals("ab")) {
                synchronized (lockA) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        exchange.sendResponseHeaders(503, -1L);
                        return;
                    }

                    synchronized (lockB) {
                        exchange.sendResponseHeaders(200, -1L);
                    }
                }
            } else if (order.equals("ba")) {
                synchronized (lockB) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        exchange.sendResponseHeaders(503, -1L);
                        return;
                    }

                    synchronized (lockA) {
                        exchange.sendResponseHeaders(200, -1L);
                    }
                }
            } else {
                exchange.sendResponseHeaders(400, -1L);
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw e;
        }
    }

    // методы принимают максимум один параметр
    private static String parseQueryParam(String query, String name) {
        if (query == null || query.isEmpty()) {
            return null;
        }

        int eqIdx = query.indexOf('=');
        if (eqIdx < 0) {
            return null;
        }

        if (!query.substring(0, eqIdx).equals(name)) {
            return null;
        }

        return query.substring(eqIdx + 1);
    }

    private static int parseIntegerQueryParam(String query, String paramName) {
        String value = parseQueryParam(query, paramName);
        try {
            return value != null && !value.isEmpty() ? Integer.parseInt(value) : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
