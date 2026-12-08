//package br.com.ian.cf.infrastructure.adapter.output.banking.pluggy;
//
//import ai.pluggy.client.PluggyClient;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api")
//public class ConnectTokenController {
//
//    private final PluggyClient pluggy = new PluggyClient(
//        System.getenv("CLIENT_ID"),
//        System.getenv("CLIENT_SECRET")
//    );
//
//    @PostMapping("/connect-token")
//    public Map<String, String> createConnectToken(@RequestBody Map<String, String> body) {
//        String clientUserId = body.get("clientUserId");
//
//        var connectToken = pluggy.createConnectToken(clientUserId);
//
//        return Map.of("accessToken", connectToken.getAccessToken());
//    }
//}