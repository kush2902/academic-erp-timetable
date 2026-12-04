import { useState } from "react";
import WeekGrid from "./WeekGrid.jsx";
import CourseDetails from "./CourseDetails.jsx";

export default function TimetableView({ timetable }) {
  const [selectedCode, setSelectedCode] = useState(null);
  const { studentName, rollNumber, domain, courses, slots } = timetable;
  const selected = courses.find((c) => c.courseCode === selectedCode);

  return (
    <section>
      <h2>{studentName} ({rollNumber})</h2>
      <p>{domain}</p>
      {courses.length === 0 ? (
        <p className="empty">No courses have been selected yet.</p>
      ) : (
        <>
          {slots.some((s) => s.clash) && (
            <p className="warning">Some classes clash. They are marked in the timetable.</p>
          )}
          <WeekGrid slots={slots} onSelect={setSelectedCode} />
          <h3>Selected courses</h3>
          <p>Select a course to see its details.</p>
          <div className="courses">
            {courses.map((c) => (
              <button key={c.courseCode} aria-pressed={c.courseCode === selectedCode}
                      onClick={() => setSelectedCode(c.courseCode)}>
                {c.courseCode}: {c.name}
              </button>
            ))}
          </div>
          {selected && (
            <CourseDetails course={selected}
                           slots={slots.filter((s) => s.courseCode === selected.courseCode)} />
          )}
        </>
      )}
    </section>
  );
}
