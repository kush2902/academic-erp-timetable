export default function CourseDetails({ course, slots }) {
  return (
    <article className="details">
      <h3>{course.courseCode}: {course.name}</h3>
      <dl>
        <dt>Credits</dt><dd>{course.credits}</dd>
        <dt>Faculty</dt><dd>{course.faculty.join(", ")}</dd>
        <dt>Specialisation</dt><dd>{course.specialisations.join(", ")}</dd>
        <dt>Schedule and room</dt>
        <dd>
          {slots.length === 0
            ? "To be announced"
            : slots.map((s) => (
                <div key={s.day + s.startTime}>
                  {s.day} {s.startTime} - {s.endTime}, room: {s.room}, building: {s.building}
                </div>
              ))}
        </dd>
      </dl>
    </article>
  );
}
