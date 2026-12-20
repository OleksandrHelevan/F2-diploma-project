type Brick = { x: number; w: number; tone: number };

const EVEN: Array<[number, number]> = [
  [30, 1],
  [30, 2],
  [36, 1],
];
const ODD: Array<[number, number]> = [
  [14, 2],
  [30, 3],
  [30, 1],
  [20, 2],
];

const layRow = (pattern: Array<[number, number]>, shift: number): Brick[] => {
  let x = 0;
  return pattern.map(([w, tone], index) => {
    const brick = { x, w, tone: (tone + shift + index) % 4 === 0 ? 4 : tone };
    x += w + 2;
    return brick;
  });
};

const ROWS: Brick[][] = [
  layRow(EVEN, 0),
  layRow(ODD, 1),
  layRow(EVEN, 2),
  layRow(ODD, 3),
  layRow(EVEN, 1),
  layRow(ODD, 2).slice(0, 2),
];

const ROW_STEP = 14.5;
const BRICK_H = 12;

export function HeroWall() {
  let order = 0;
  return (
    <div className="hero-wall relative aspect-[5/4] w-full" aria-hidden="true">
      {ROWS.map((row, rowIndex) =>
        row.map((brick) => {
          const i = order++;
          return (
            <span
              key={`${rowIndex}-${brick.x}`}
              className={`hero-brick hero-tone-${brick.tone}`}
              style={
                {
                  left: `${brick.x}%`,
                  width: `${brick.w}%`,
                  top: `${100 - BRICK_H - rowIndex * ROW_STEP}%`,
                  height: `${BRICK_H}%`,
                  "--i": i,
                } as React.CSSProperties
              }
            />
          );
        }),
      )}
      <span
        className="hero-slot"
        style={{
          left: "48%",
          width: "30%",
          top: `${100 - BRICK_H - 5 * ROW_STEP}%`,
          height: `${BRICK_H}%`,
        }}
      />
      <span
        className="hero-laid"
        style={
          {
            left: "48%",
            width: "30%",
            top: `${100 - BRICK_H - 5 * ROW_STEP}%`,
            height: `${BRICK_H}%`,
            "--i": order,
          } as React.CSSProperties
        }
      />
    </div>
  );
}
