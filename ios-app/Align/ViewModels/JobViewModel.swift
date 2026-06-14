//
//  JobViewModel.swift
//  Align
//

import Foundation
import Combine

class JobViewModel: ObservableObject {
    @Published var jobs: [Job] = []
    @Published var isLoading = false
    
    init() {
        loadJobs()
    }
    
    func loadJobs() {
        isLoading = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            self.isLoading = false
            self.jobs = [
                Job(
                    id: "job_1",
                    title: "Terminal SDK Dev Lead",
                    company: "Stripe",
                    location: "Remote / San Francisco",
                    salary: "$180k - $240k",
                    skillsRequired: "Swift, Kotlin, CoreData, Payments",
                    description: "Lead architecture for next-generation terminal SDK payloads. Coordinate sub-second ledger connections across wide terminal constraints.",
                    matchScore: 96,
                    isApplied: false
                ),
                Job(
                    id: "job_2",
                    title: "iOS Interactive Architect",
                    company: "CRED",
                    location: "Bangalore / Hybrid",
                    salary: "$120k",
                    skillsRequired: "SwiftUI, Figma, Motion, Metal",
                    description: "Deliver extreme visual animations, luxury direct-to-consumer features, and pixel-precise, highly composable design library platforms.",
                    matchScore: 92,
                    isApplied: false
                ),
                Job(
                    id: "job_3",
                    title: "Senior Android / iOS Engineer",
                    company: "Razorpay",
                    location: "Remote",
                    salary: "$150k",
                    skillsRequired: "Kotlin, Swift, Compose, SwiftUI",
                    description: "Optimize secure checkout components. Implement fluid payment routing adapters across emerging networks.",
                    matchScore: 88,
                    isApplied: false
                )
            ]
        }
    }
    
    func applyToJob(jobId: String) {
        if let index = jobs.firstIndex(where: { $0.id == jobId }) {
            jobs[index].isApplied = true
        }
    }
}
