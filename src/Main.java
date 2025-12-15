import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import domain.CepDto;

import java.io.FileWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        List<CepDto> ceps = new ArrayList<>();
        String action = "";

        System.out.println("Bem vindo ao buscador de CEP!");

        Gson gson =
                new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_DOTS).setPrettyPrinting().create();

        Scanner sc = new Scanner(System.in);

        System.out.println("Você deseja buscar uma CEP ou sair? (Digite 'sair' para encerrar)");
        action = sc.nextLine();

        while (!action.equals("sair")) {
            System.out.println("Digite o CEP para busca:");
            String cepInput = sc.nextLine();

            String url = "https://viacep.com.br/ws/" + cepInput + "/json/";

            try {

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .build();

                HttpResponse<String> response = client
                        .send(request, HttpResponse.BodyHandlers.ofString());

                String json = response.body();

                CepDto cepDto = gson.fromJson(json, CepDto.class);


                System.out.println("Resultado da busca:");
                System.out.println(gson.toJson(cepDto));

                if (cepDto != null) {
                    ceps.add(cepDto);

                    FileWriter fw = new FileWriter("ceps.json");
                    fw.write(gson.toJson(ceps));
                    fw.close();
                }

            } catch (Exception e) {
                System.out.println("Erro ao buscar o CEP: " + e.getMessage());
            }

            System.out.println("Você deseja buscar outro CEP ou sair? (Digite 'sair' para encerrar)");
            action = sc.nextLine();
        }


        sc.close();


    }
}