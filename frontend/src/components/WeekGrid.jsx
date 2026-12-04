const WEEKDAYS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"];
const WEEKEND = ["SATURDAY", "SUNDAY"];

export default function WeekGrid({ slots, onSelect }) {
  // Weekend columns appear only if there is a class on them
  const days = [...WEEKDAYS, ...WEEKEND.filter((d) => slots.some((s) => s.day === d))];

  return (
    <div className="week">
      {days.map((day) => {
        const classes = slots.filter((s) => s.day === day);
        return (
          <div key={day} className="day">
            <h4>{day[0] + day.slice(1).toLowerCase()}</h4>
            {classes.length === 0 && <p className="empty">No classes</p>}
            {classes.map((s) => (
              <button key={s.courseCode + s.startTime} className={s.clash ? "slot clash" : "slot"}
                      onClick={() => onSelect(s.courseCode)}>
                <strong>{s.startTime} - {s.endTime}</strong>
                <span>{s.courseCode} {s.courseName}</span>
                <span>Room: {s.room}</span>
                {s.clash && <em>Clash</em>}
              </button>
            ))}
          </div>
        );
      })}
    </div>
  );
}
