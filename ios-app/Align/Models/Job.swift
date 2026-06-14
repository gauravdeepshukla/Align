//
//  Job.swift
//  Align
//

import Foundation

struct Job: Identifiable, Codable, Equatable {
    var id: String
    var title: String
    var company: String
    var location: String
    var salary: String
    var skillsRequired: String
    var description: String
    var matchScore: Int
    var isApplied: Bool
}
