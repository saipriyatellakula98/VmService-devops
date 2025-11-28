package com.example.VmService.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.VmService.config.VictoriaMetricsProperties;
import com.example.VmService.model.KpiMetricRequest;

import reactor.core.publisher.Mono;

@Service
public class VictoriaMetricsServiceWebClient {

	private final WebClient webClient;
	private final VictoriaMetricsProperties properties;

	public VictoriaMetricsServiceWebClient(VictoriaMetricsProperties properties) {
		this.properties = properties;
		this.webClient = WebClient.builder().baseUrl(properties.getImportUrl()).build();
	}

	public void sendMetric(KpiMetricRequest request) {
		// Build line protocol: metricName{labels} value timestamp
		// Example:
		// snmp_if_in_octets{device="router1",interface="Gig0/1"} 12345 1763460214263
		StringBuilder sb = new StringBuilder();

		sb.append(request.getMetricName());

		sb.append("{");
		if (request.getDevice() != null) {
			sb.append("device=\"").append(escapeLabelValue(request.getDevice())).append("\"");
		}
		if (request.getInterfaceName() != null) {
			if (sb.charAt(sb.length() - 1) != '{') {
				sb.append(",");
			}
			sb.append("interface=\"").append(escapeLabelValue(request.getInterfaceName())).append("\"");
		}
		sb.append("}");

		sb.append(" ");
		sb.append(request.getValue());

		if (request.getTimestamp() != null) {
			// Victoria expects timestamp in milliseconds or nanoseconds; assume ms here
			sb.append(" ").append(request.getTimestamp());
		}

		sb.append("\n"); // support multi-line if needed later

		String body = sb.toString();

		// Fire-and-forget, or you can block()
		webClient.post().contentType(MediaType.TEXT_PLAIN).bodyValue(body).retrieve().bodyToMono(String.class)
				.onErrorResume(ex -> {
					ex.printStackTrace();
					return Mono.empty();
				}).subscribe();
	}

	private String escapeLabelValue(String value) {
		// Minimal escaping for quotes and backslashes
		return value.replace("\\", "\\\\").replace("\"", "\\\"");
	}
}
