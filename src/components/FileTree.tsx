import { useState } from 'react';
import type { TreeNode } from '../data/files';

interface Props {
  nodes: TreeNode[];
  selected: string;
  onSelect: (path: string) => void;
}

const extColor: Record<string, string> = {
  kt: 'bg-violet-400',
  kts: 'bg-emerald-400',
  xml: 'bg-orange-400',
  properties: 'bg-slate-400',
  pro: 'bg-slate-400',
  md: 'bg-sky-400',
  webp: 'bg-rose-400',
  png: 'bg-rose-400',
};

function Row({ node, depth, selected, onSelect }: { node: TreeNode; depth: number } & Omit<Props, 'nodes'>) {
  const [open, setOpen] = useState(true);
  const pad = { paddingLeft: 10 + depth * 14 };

  if (node.children) {
    return (
      <div>
        <button
          onClick={() => setOpen(!open)}
          style={pad}
          className="flex w-full items-center gap-1.5 rounded-lg py-1.5 pr-2 text-left text-[13px] font-medium text-slate-700 hover:bg-slate-100"
        >
          <span className={`inline-block text-[10px] text-slate-400 transition ${open ? 'rotate-90' : ''}`}>▶</span>
          <span className="truncate">{node.name}</span>
        </button>
        {open &&
          node.children.map((c) => (
            <Row key={c.path} node={c} depth={depth + 1} selected={selected} onSelect={onSelect} />
          ))}
      </div>
    );
  }

  const active = selected === node.path;
  return (
    <button
      onClick={() => onSelect(node.path)}
      style={pad}
      className={`flex w-full items-center gap-2 rounded-lg py-1.5 pr-2 text-left text-[13px] transition ${
        active ? 'bg-[#DCE9F7] font-semibold text-[#2B5B84]' : 'text-slate-600 hover:bg-slate-100'
      }`}
    >
      <span className={`h-2 w-2 shrink-0 rounded-full ${extColor[node.file?.ext ?? ''] ?? 'bg-slate-300'}`} />
      <span className="truncate">{node.name}</span>
    </button>
  );
}

export function FileTree({ nodes, selected, onSelect }: Props) {
  return (
    <div className="space-y-0.5">
      {nodes.map((n) => (
        <Row key={n.path} node={n} depth={0} selected={selected} onSelect={onSelect} />
      ))}
    </div>
  );
}
