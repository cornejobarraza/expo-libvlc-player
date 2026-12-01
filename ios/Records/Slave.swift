import ExpoModulesCore

struct Slave: Record {
  @Field var type: String = ""
  @Field var source: String = ""
  @Field var selected: Bool? = false
}

extension Slave: Equatable {
  static func == (lhs: Slave, rhs: Slave) -> Bool {
    (lhs.type, lhs.source, lhs.selected) ==
      (rhs.type, rhs.source, rhs.selected)
  }
}
