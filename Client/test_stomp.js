const { Client } = require("@stomp/stompjs");
const client = new Client();
console.log(client.connected);
