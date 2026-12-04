# Selenium Grid and RemoteWebDriver: explainer video script

**Length:** about 90 seconds  
**Code:** `src/test/java/lessons/Lesson12SeleniumGridTest.java`  
**Format:** screen recording of the IDE + terminal + demo app, with voice-over

| Time | On screen | Narration |
|------|-----------|-----------|
| 0:00 | Title card: **Selenium Grid** | Need Firefox on Linux and Chrome on Windows at the same time? That's Selenium Grid. |
| 0:10 | Diagram: tests → Router → Distributor → nodes | Tests send commands to one URL. The Grid routes each session to a node with the right browser. |
| 0:22 | docker-compose.grid.yml, then `docker compose up` | One command starts a hub, a Chrome node and a Firefox node. |
| 0:34 | Code: `new RemoteWebDriver(url, options)` | RemoteWebDriver sends the same commands over the network. The options pick the browser. |
| 0:46 | Terminal: `-DgridUrl=http://localhost:4444 -DappHost=host.docker.internal` | Inside Docker, localhost is the container. host.docker.internal reaches your machine. |
| 0:58 | Browser: localhost:7900 noVNC | Watch the test run live on the node. |
| 1:12 | Text overlay: **Interview tip** | On a Grid, uploads need LocalFileDetector. |
| 1:22 | Closing card | Same test code. Different machines. Try it yourself: `mvn test -Dtest=Lesson12SeleniumGridTest`. |

## Interview soundbite

> RemoteWebDriver sends WebDriver commands to a Grid; the app URL must be reachable from the node.
