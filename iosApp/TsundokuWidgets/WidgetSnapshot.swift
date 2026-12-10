import Foundation

/// Mirrors the Kotlin `WidgetSnapshot`. The JSON is a contract: `WidgetSnapshotContractTest` pins its shape,
/// so a change there means a change here.
struct WidgetSnapshot: Decodable {
    var signedIn: Bool
    var arrivals: [WidgetArrival]
    var unread: Int
    var reading: Int
    var oldestUnreadSince: String?
    /// Optional so a snapshot written by an older app still reads.
    var pile: [WidgetPileBook]?

    var pileBooks: [WidgetPileBook] { pile ?? [] }

    static let signedOut = WidgetSnapshot(signedIn: false, arrivals: [], unread: 0, reading: 0, oldestUnreadSince: nil, pile: nil)

    static func read() -> WidgetSnapshot {
        guard
            let group = Bundle.main.object(forInfoDictionaryKey: "TsundokuAppGroup") as? String,
            let container = FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: group),
            let data = try? Data(contentsOf: container.appendingPathComponent("widget_snapshot.json")),
            let snapshot = try? JSONDecoder().decode(WidgetSnapshot.self, from: data)
        else { return .signedOut }
        return snapshot
    }

    func arrivals(on today: String) -> [WidgetArrival] {
        arrivals.filter { !$0.isRelease || $0.date >= today }
    }

    func oldestWaitingDays(on today: String) -> Int? {
        oldestUnreadSince.flatMap { IsoDay.days(from: $0, to: today) }.map { max($0, 0) }
    }
}

struct WidgetArrival: Decodable, Identifiable {
    var id: String
    var title: String
    var volume: String
    var date: String
    var status: String
    /// Optional so a snapshot written by an older app still reads.
    var estimated: Bool?

    var isEstimate: Bool { estimated ?? false }

    var isRelease: Bool { status == "ORDERED" }

    var label: String { [title, volume].filter { !$0.isEmpty }.joined(separator: " ") }

    var url: URL? { URL(string: "tsundokus://tsundokus.uk/orders/\(id)") }
}

/// ISO `yyyy-MM-dd` days in the device's calendar and time zone.
enum IsoDay {
    private static let calendar = Calendar.current

    static func string(for date: Date) -> String {
        let parts = calendar.dateComponents([.year, .month, .day], from: date)
        return String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
    }

    static func date(from iso: String) -> Date? {
        let parts = iso.split(separator: "-").compactMap { Int($0) }
        guard parts.count == 3 else { return nil }
        return calendar.date(from: DateComponents(year: parts[0], month: parts[1], day: parts[2]))
    }

    static func adding(_ days: Int, to iso: String) -> String? {
        date(from: iso).flatMap { calendar.date(byAdding: .day, value: days, to: $0) }.map(string(for:))
    }

    static func days(from start: String, to end: String) -> Int? {
        guard let from = date(from: start), let to = date(from: end) else { return nil }
        return calendar.dateComponents([.day], from: from, to: to).day
    }

    static func midnights(after date: Date, count: Int) -> [Date] {
        let first = calendar.startOfDay(for: date)
        return (1...count).compactMap { calendar.date(byAdding: .day, value: $0, to: first) }
    }
}
