package bot.preco.pricebot.services;

import bot.preco.pricebot.models.Product;
import bot.preco.pricebot.repositories.ProductRepository;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;


@Component
public class PriceTracker {

    private ProductRepository productRepository;
    private BotService botService;

    public PriceTracker(ProductRepository productRepository, BotService botService) {
        this.productRepository = productRepository;
        this.botService = botService;
    }

    @Scheduled(fixedRate = 1000 * 60 * 60)
    public void runJsoup() {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            System.out.println("Nenhum produto encontrado na base de dados. O rastreador irá esperar.");
            return;
        }

        List<String> userAgents = Arrays.asList(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Safari/605.1.15",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:128.0) Gecko/20100101 Firefox/128.0",
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
        );

        Random random = new Random();
        String ua = userAgents.get(random.nextInt(userAgents.size()));

        for (Product product : products) {
            try {
                Document doc = Jsoup.connect(product.getUrl())
                        .userAgent(ua)
                        .get();

                String cashPrice = doc.select("h4.text-4xl").text();

                Double currentCashPrice = parsePrice(cashPrice);

                if (product.getCashPrice() == null) {
                    product.setCashPrice(currentCashPrice);
                    productRepository.save(product);
                } else if (currentCashPrice < product.getCashPrice() || currentCashPrice > product.getCashPrice()) {
                    botService.sendMessage(product.getChannelId(),
                             "Novo preço do produto: R$" + currentCashPrice + "Antes era: R$" + product.getCashPrice() + "\n" + "Link: " + product.getUrl()
                    );
                    product.setCashPrice(currentCashPrice);
                    productRepository.save(product);
                }

            }catch (IOException e){
                System.err.println("Erro ao conectar a URL ou extrair dados: " + e.getMessage());
            }

            try {
                int randomDelay = new Random().nextInt(5001) + 1000;
                System.out.println("Aguardando " + (randomDelay * 1000) + " segundos");
                Thread.sleep(randomDelay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private double parsePrice(String priceStr) {
        return Double.parseDouble(priceStr.replaceAll("[^\\d,]", "").replace(",", "."));
    }
}
