package bot.preco.pricebot.services;

import bot.preco.pricebot.botUtil.DiscordBotListener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class BotService {

    @Value("${dc.token}")
    private String discordToken;

    private JDA jda;

    @Bean
    public JDA getJDA(DiscordBotListener botListener){
        jda = JDABuilder.createDefault(discordToken)
                .addEventListeners(botListener)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .build();
        return jda;
    }

    public void sendMessage(long channelId, String message) {
        if (jda != null) {
            MessageChannel channel = jda.getChannelById(MessageChannel.class, channelId);
            if (channel != null) {
                channel.sendMessage(message).queue();
            }
        }
    }
}
