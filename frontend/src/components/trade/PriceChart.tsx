import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  ResponsiveContainer,
  CartesianGrid,
} from 'recharts';

export default function PriceChart({
  data,
}: {
  data: { date: string; value: number }[];
}) {
  return (
    <div className="w-full">
      <ResponsiveContainer width="100%" height={160}>
        <LineChart
          data={data}
          margin={{ left: 0, right: 10, top: 10, bottom: 0 }}
        >
          <CartesianGrid
            stroke="var(--divider-1)"
            strokeDasharray="3 3"
            vertical={false}
          />
          <XAxis
            dataKey="date"
            axisLine={false}
            tickLine={false}
            tick={{ fontSize: 12, fill: 'var(--text-3)' }}
          />
          <YAxis
            domain={['dataMin - 100', 'dataMax + 100']}
            axisLine={false}
            tickLine={false}
            width={40}
            tick={{ fontSize: 12, fill: 'var(--text-3)' }}
          />
          <Line
            type="linear"
            dataKey="value"
            stroke="var(--primary)"
            strokeWidth={2}
            dot={{ r: 2, fill: 'var(--primary)' }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
