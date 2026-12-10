import Foundation

/// The same rules as `ArrivalWording.kt`; the iOS widget runs without Kotlin, so they are repeated here.
enum ArrivalPhrase {
    case releases
    case arrives
    case delayedTo
    case overdue
}

extension WidgetArrival {
    func phrase(on today: String) -> ArrivalPhrase {
        if isRelease { return .releases }
        if date < today { return .overdue }
        return status == "DELAYED" ? .delayedTo : .arrives
    }

    func detail(on today: String) -> String {
        let day = dayName(date, today: today)
        switch phrase(on: today) {
        case .releases: return String(localized: "Releases \(day)")
        case .arrives:
            return isEstimate ? String(localized: "Arrives around \(day)") : String(localized: "Arrives \(day)")
        case .delayedTo: return String(localized: "Delayed to \(day)")
        case .overdue:
            return isEstimate ? String(localized: "Was due around \(day)") : String(localized: "Was due \(day)")
        }
    }
}

func dayName(_ iso: String, today: String) -> String {
    if iso == today { return String(localized: "today") }
    if iso == IsoDay.adding(1, to: today) { return String(localized: "tomorrow") }
    guard let date = IsoDay.date(from: iso) else { return iso }
    return date.formatted(.dateTime.weekday(.abbreviated).day().month(.abbreviated))
}
