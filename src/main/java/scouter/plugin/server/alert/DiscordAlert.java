package scouter.plugin.server.alert;

import static java.nio.charset.StandardCharsets.UTF_8;
import static scouter.lang.plugin.PluginConstants.PLUGIN_SERVER_ALERT;
import static scouter.lang.plugin.PluginConstants.PLUGIN_SERVER_XLOG;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import scouter.lang.TextTypes;
import scouter.lang.pack.AlertPack;
import scouter.lang.pack.XLogPack;
import scouter.lang.plugin.annotation.ServerPlugin;
import scouter.server.Configure;
import scouter.server.Logger;
import scouter.server.core.AgentManager;
import scouter.server.db.TextRD;
import scouter.util.DateUtil;

public class DiscordAlert {

	private final Configure conf = Configure.getInstance();

	@ServerPlugin(PLUGIN_SERVER_ALERT)
	public void alert(AlertPack pack) {
		String webhookUrl = conf.getValue("ext_plugin_discord_webhook_url", "");

		if (webhookUrl.isEmpty())
			return;

		String agentName = AgentManager.getAgentName(pack.objHash);
		String levelName = getLevelName(pack.level);
		int color = getColor(pack.level);

		String timezone = conf.getValue("ext_plugin_discord_timezone", "UTC");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		sdf.setTimeZone(TimeZone.getTimeZone(timezone));
		String timestamp = sdf.format(new Date(pack.time));

		String payload = String.format(
			"{\"embeds\": [{" +
				"\"title\": \"Server Alert\"," +
				"\"color\": %d," +
				"\"fields\": [" +
				"{\"name\": \"Time\", \"value\": \"%s\", \"inline\": false}," +
				"{\"name\": \"Level\", \"value\": \"%s\", \"inline\": true}," +
				"{\"name\": \"Agent\", \"value\": \"%s\", \"inline\": true}," +
				"{\"name\": \"Title\", \"value\": \"%s\", \"inline\": false}," +
				"{\"name\": \"Message\", \"value\": \"%s\", \"inline\": false}" +
				"]" +
				"}]}",
			color, timestamp, levelName, agentName, pack.title, pack.message
		);

		sendDiscord(webhookUrl, payload);
	}

	@ServerPlugin(PLUGIN_SERVER_XLOG)
	public void xlog(XLogPack pack) {
		boolean enabled = conf.getBoolean("ext_plugin_discord_xlog_enabled", false);

		if (!enabled)
			return;

		int threshold = conf.getInt("ext_plugin_discord_xlog_elapsed_threshold", 2000);

		if (pack.elapsed < threshold)
			return;

		String webhookUrl = conf.getValue("ext_plugin_discord_webhook_url", "");

		if (webhookUrl.isEmpty())
			return;

		String agentName = AgentManager.getAgentName(pack.objHash);
		String serviceName = TextRD.getString(DateUtil.yyyymmdd(pack.endTime), TextTypes.SERVICE, pack.service);

		String timezone = conf.getValue("ext_plugin_discord_timezone", "UTC");
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		sdf.setTimeZone(TimeZone.getTimeZone(timezone));
		String timestamp = sdf.format(new Date(pack.endTime));

		String httpMethod = "GET";
		String endpoint = serviceName;

		if (serviceName != null && serviceName.contains("<") && serviceName.endsWith(">")) {
			int methodStart = serviceName.lastIndexOf("<");
			httpMethod = serviceName.substring(methodStart + 1, serviceName.length() - 1);
			endpoint = serviceName.substring(0, methodStart);
		}

		int color = 15105570;

		String payload = String.format(
			"{\"embeds\": [{" +
				"\"title\": \"Slow API Detected\"," +
				"\"color\": %d," +
				"\"fields\": [" +
				"{\"name\": \"Time\", \"value\": \"%s\", \"inline\": true}," +
				"{\"name\": \"Agent\", \"value\": \"%s\", \"inline\": false}," +
				"{\"name\": \"API\", \"value\": \"%s  %s\", \"inline\": true}," +
				"{\"name\": \"Elapsed\", \"value\": \"%d ms\", \"inline\": true}" +
				"]" +
				"}]}",
			color, timestamp, agentName, httpMethod, endpoint, pack.elapsed
		);

		sendDiscord(webhookUrl, payload);
	}

	private String getLevelName(int level) {
		switch (level) {
			case 0:
				return "Info";
			case 1:
				return "Warn";
			case 2:
				return "Error";
			case 3:
				return "Fatal";
			default:
				return "Unknown";
		}
	}

	private int getColor(int level) {
		switch (level) {
			case 0:
				return 3447003;   // Blue
			case 1:
				return 16776960;  // Yellow
			case 2:
				return 15158332;  // Red
			case 3:
				return 10038562;  // Dark Red
			default:
				return 9807270;   // Grey
		}
	}

	private void sendDiscord(String webhookUrl, String payload) {
		try {
			URI uri = URI.create(webhookUrl);
			HttpURLConnection conn = (HttpURLConnection)uri.toURL().openConnection();

			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setDoOutput(true);

			try (OutputStream os = conn.getOutputStream()) {
				os.write(payload.getBytes(UTF_8));
			}

			int responseCode = conn.getResponseCode();

			if (responseCode != 204 && responseCode != 200) {
				Logger.println("Discord webhook failed: " + responseCode);
			}
		} catch (Exception e) {
			Logger.println("Discord webhook error: " + e.getMessage());
		}
	}
}
