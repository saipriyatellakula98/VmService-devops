package com.example.VmService.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.VmService.model.KpiMetricRequest;
import com.example.VmService.service.VictoriaMetricsServiceRestTemplate;
//import com.example.VmService.service.VictoriaMetricsServiceWebClient;

@RestController
@RequestMapping("/metrics")
public class MetricsController {

//	private final VictoriaMetricsServiceWebClient vmService;
//
//	public MetricsController(VictoriaMetricsServiceWebClient vmService) {
//		this.vmService = vmService;
//	}
	private final VictoriaMetricsServiceRestTemplate VictoriaMetricsServiceRestTemplate;

	public MetricsController(VictoriaMetricsServiceRestTemplate VictoriaMetricsServiceRestTemplate) {
		this.VictoriaMetricsServiceRestTemplate = VictoriaMetricsServiceRestTemplate;
	}

	@PostMapping("/pmMetrics")
	public <vmService> ResponseEntity<String> pushMetric(@RequestBody KpiMetricRequest request) {
		VictoriaMetricsServiceRestTemplate.sendMetric(request);
		return ResponseEntity.ok("Metric sent to VictoriaMetrics");
	}
}
