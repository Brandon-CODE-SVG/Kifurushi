package com.example.kifurushios.controller;

import com.example.kifurushios.dto.AgentLocation;
import com.example.kifurushios.dto.RevenueStat;
import com.example.kifurushios.entity.*;
import com.example.kifurushios.repository.AgentRepository;
import com.example.kifurushios.repository.ParcelReportRepository;
import com.example.kifurushios.repository.ParcelRepository;
import com.example.kifurushios.repository.WalletTransactionRepository;
import com.example.kifurushios.service.AdminService;
import com.example.kifurushios.service.AgentService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AgentRepository agentRepository;
    private final ParcelRepository parcelRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final AgentService agentService;
    private final ParcelReportRepository parcelReportRepository;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(){
        return ResponseEntity.ok(adminService.getSystemStats());

    }


    @GetMapping("/revenue-stats")
    public ResponseEntity<List<RevenueStat>> getRevenueStats(Locale locale){
        // In a real app, you would run a SQL query:
        // SELECT DATE(created_at), SUM(amount) FROM transactions GROUP BY DATE...

        // For the MVP, we will simulate the last 7 days of data
        List<RevenueStat> stats =  new ArrayList<>();
        LocalDate today = LocalDate.now();
        Random random = new Random();

        for(int i=6; i>=0; i--){
            LocalDate date = today.minusDays(i);
            String dayName = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            // Random Revenue between 1000 and 5000 for demo
            double amount = 1000 + (4000 * random.nextDouble());

            stats.add(new RevenueStat(dayName, Math.round(amount * 100.0)/ 100.0));
        }
        return ResponseEntity.ok(stats);
    }
    // DATA FOR THE MAP

    @GetMapping("/agent-locations")
    ResponseEntity<List<AgentLocation>> getAgentLocations(){
        List<Agent> agents = agentRepository.findAll();
        List<AgentLocation> locations = new ArrayList<>();
        for(Agent agent : agents){

            if(agent.getLatitude() !=null && agent.getLongitude() !=null){
                locations.add(new AgentLocation(
                        agent.getShopName(),
                        agent.getLatitude(),
                        agent.getLongitude(),
                        "Active"
                ));
            }
        }
        return ResponseEntity.ok(locations);
    }

    @GetMapping("/agents")
    public ResponseEntity<List<Agent>> getAllAgent(){
        return ResponseEntity.ok(agentRepository.findAll());
    }

    //Change AGENT status
    @PostMapping("/agent/{id}/status")
    public ResponseEntity<?> updatedAgentStatus(@PathVariable Long id, @RequestParam String status){
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        agent.setStatus(AgentStatus.valueOf(status.toUpperCase()));
        agentRepository.save(agent);

        return ResponseEntity.ok(java.util.Map.of("message", "Agent status updated to " + status));

    }

    @GetMapping("/parcels/live")
    public ResponseEntity<List<Parcel>> getLiveParcels(){
        // In real app, filtering happens in the SQL query for performance.
        // For MVP, we filter in java
        List<Parcel> all = parcelRepository.findAll();
        List<Parcel> live = new ArrayList<>();

        for(Parcel p : all){
            // we only want the active parcels
            if(p.getStatus() == ParcelStatus.DEPOSITED){
                live.add(p);
            }
        }
        return ResponseEntity.ok(live);
    }


    @PostMapping("/parcels/{trackingNumber}/status")
    public ResponseEntity<?> updateParcelStatus(@PathVariable String trackingNumber, @RequestParam String status){
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber).orElseThrow(
                ()-> new RuntimeException("Parcel not found")
        );
        //Convert String to enum
        try{
            ParcelStatus newStatus = ParcelStatus.valueOf(status.toUpperCase());
            parcel.setStatus(newStatus);
            parcelRepository.save(parcel);
            return ResponseEntity.ok(Map.of("message", "Parcel marked as " + status));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().body("Invalid Status");
        }

    }


    @GetMapping("/finance/transactions")
    public ResponseEntity<List<WalletTransaction>> getAllTransaction(){
        return ResponseEntity.ok(walletTransactionRepository.findAllByOrderByTimestampDesc());
    }


    //Calls this to see who to approve

    @GetMapping("/admin/pending")
    public ResponseEntity<List<Agent>> getPendingAgents(){
        return ResponseEntity.ok(adminService.getPendingAgents());
    }

    // Called when admin clicks approved

    @PatchMapping("/admin/approve/{id}")
    public ResponseEntity<?> approveAgent(@PathVariable Long id){
        adminService.approveAgent(id);
        return ResponseEntity.ok(Collections.singletonMap("message", "Agent approved succesfully"));
    }


    @GetMapping("/reports")
    public ResponseEntity<List<ParcelReport>> getAllParcelReports(){
        List<ParcelReport> reports = parcelReportRepository.findAll(Sort.by(Sort.Direction.DESC, "timestamp"));
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary(){
        //Fetch count from the database
        long totalAgents = agentRepository.count();
        long activeParcels = parcelRepository.count();

        return ResponseEntity.ok(Map.of("totalAgents", totalAgents,
                                        "activeParcels", activeParcels));
    }

    @PutMapping("/reports/{id}/resolve")
    public ResponseEntity<?> resolveReport(@PathVariable Long id){
        Optional<ParcelReport> reportOpt = parcelReportRepository.findById(id);

        if(reportOpt.isPresent()){
            ParcelReport report = reportOpt.get();
            report.setStatus("RESOLVED");
            parcelReportRepository.save(report);

            return ResponseEntity.ok(Map.of("message", "Report marked as resolved!"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Report not found"));
    }
}
