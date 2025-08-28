package bot.preco.pricebot.botUtil;

import bot.preco.pricebot.models.Product;
import bot.preco.pricebot.repositories.ProductRepository;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class DiscordBotListener extends ListenerAdapter {
    private ProductRepository productRepository;

    public DiscordBotListener(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String message = event.getMessage().getContentRaw();

        if(message.startsWith("!add")) {

            String url = message.substring("!add ".length());

            Optional<Product> existingProduct = productRepository.findByUrl(url);

            if(existingProduct.isPresent()) {
                event.getChannel().sendMessage("Este produto ja está sendo monitorado").queue();
            }else {
                try {
                    Product product = getInfo(url);
                    product.setChannelId(event.getChannel().getIdLong());
                    productRepository.save(product);
                    event.getChannel().sendMessage("Esse produto começou a ser monitorado! :)").queue();

                } catch (IOException e) {
                    event.getChannel().sendMessage("Verifique se a url está correta.").queue();
                }
            }

        }
    }

    public Product getInfo(String url) throws IOException {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .get();

        Elements name = doc.select("h1.text-black-800");
        Elements price = doc.select("h4.text-4xl");

        if (name.isEmpty() || price.isEmpty()) {
            throw new IOException("Não foi possível encontrar o nome ou o preço na página.");
        }

        Product newProduct = new Product();
        newProduct.setUrl(url);
        newProduct.setName(name.text());
        newProduct.setCashPrice(parsePrice(price.text()));

       return newProduct;
    }

    private double parsePrice(String priceStr) {
        return Double.parseDouble(priceStr.replaceAll("[^\\d,]", "").replace(",", "."));
    }
}
