package com.example.VmService.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.VmService.config.VictoriaMetricsProperties;
import com.example.VmService.model.KpiMetricRequest;

@Service
public class VictoriaMetricsServiceRestTemplate {

	private final RestTemplate restTemplate;
	private final VictoriaMetricsProperties properties;

	public VictoriaMetricsServiceRestTemplate(RestTemplate restTemplate, VictoriaMetricsProperties properties) {
		this.restTemplate = restTemplate;
		this.properties = properties;
	}

	public void sendMetric(KpiMetricRequest request) {
		// Build line protocol: metricName{labels} value timestamp
		// Example:
		// snmp_if_in_octets{device="router1",interface="Gig0/1"} 12345 1763460214263
		StringBuilder sb = new StringBuilder();

		sb.append(request.getMetricName());

		sb.append("{");
		boolean hasLabel = false;
		if (request.getDevice() != null) {
			sb.append("device=\"").append(escapeLabelValue(request.getDevice())).append("\"");
			hasLabel = true;
		}
		if (request.getInterfaceName() != null) {
			if (hasLabel) {
				sb.append(",");
			}
			sb.append("interface=\"").append(escapeLabelValue(request.getInterfaceName())).append("\"");
		}
		sb.append("}");

		sb.append(" ");
		sb.append(request.getValue());

//		if (request.getTimestamp() != null) {
//			sb.append(" ").append(request.getTimestamp());
//		}
		if (request.getTimestamp() != null) {
		    long tsSeconds = request.getTimestamp() / 1000; // convert ms → s
		    sb.append(" ").append(tsSeconds);
		}


		sb.append("\n");

		String body = sb.toString();
		System.out.println("body " + body.toString());
		String url = properties.getImportUrl(); // e.g. http://localhost:8428/api/v1/import/promenthus

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.TEXT_PLAIN);

		HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

		try {
			System.out.println(">>> Sending to VictoriaMetrics: " + url);
			System.out.println(">>> Payload:\n" + body);
			// This is the actual SAVE to VictoriaMetrics
			String response = restTemplate.postForObject(url, requestEntity, String.class);
			System.out.println("VictoriaMetrics response: " + response);
			System.out.println("Sent line: " + body);
		} catch (Exception e) {
			System.err.println("Error sending metric to VictoriaMetrics: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private String escapeLabelValue(String value) {
		return value.replace("\\", "\\\\").replace("\"", "\\\"");
	}
}
