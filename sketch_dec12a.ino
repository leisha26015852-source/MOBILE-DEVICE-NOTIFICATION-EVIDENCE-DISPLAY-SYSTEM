#include <WiFi.h>
#include <WebServer.h>

const char* ssid = "Pixel_2386";
const char* password = "123456789";

WebServer server(80);

void handleNotification() {
  if (server.hasArg("plain")) {
    String data = server.arg("plain");

    Serial.println();
    Serial.println("===== NEW NOTIFICATION =====");
    Serial.println(data);
    Serial.println("============================");

    server.send(200, "text/plain", "Notification received!");
  } else {
    server.send(400, "text/plain", "No data received");
  }
}

void setup() {
  Serial.begin(115200);
  delay(1000);

  Serial.println("Connecting to WiFi...");
  WiFi.begin(ssid, password);

  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  Serial.println();
  Serial.println("WiFi connected!");
  Serial.print("ESP32 IP Address: ");
  Serial.println(WiFi.localIP());

  server.on("/notification", HTTP_POST, handleNotification);
  server.begin();

  Serial.println("Notification receiver is ready!");
}

void loop() {
  server.handleClient();
}