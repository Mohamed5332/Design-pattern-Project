"""Tiny UML class-diagram renderer: boxes + orthogonal connectors -> HTML page (A4 landscape)."""
import html

W, H = 1123, 794
LH = 10.4          # member line height
FS = 8.3           # member font size
HDR = 20           # header height without stereotype
HDR_S = 30         # header height with stereotype
PAD = 6            # compartment vertical padding
EMPTY = 8          # empty compartment height
REF_H = 34

KIND_STYLE = {
    'class':     ('#3a3f47', '#ffffff'),
    'interface': ('#1f9d6a', '#eafaf2'),
    'abstract':  ('#3366cc', '#eef3ff'),
    'ref':       ('#8a93a3', '#f3f4f7'),
}
GROUP_STYLE = {
    'blue':   ('#eef3fb', '#a9c2e8', '#dbe6f7'),
    'green':  ('#eefaf3', '#94d6b0', '#d3f2e0'),
    'yellow': ('#fdf8e6', '#e7cf72', '#f8ecb8'),
    'gray':   ('#f5f6f8', '#c6ccd6', '#e3e6ec'),
    'purple': ('#f5f1fc', '#c1aee6', '#e6dcf7'),
}


def esc(s):
    return html.escape(s, quote=False)


class Page:
    def __init__(self, number, total, subtitle, covers):
        self.number, self.total = number, total
        self.subtitle, self.covers = subtitle, covers
        self.boxes, self.groups, self.edges, self.notes = {}, [], [], []

    # ---------- elements ----------
    def group(self, x, y, w, h, title, color):
        self.groups.append((x, y, w, h, title, color))

    def cls(self, bid, x, y, w, name=None, stereo=None, fields=(), methods=(), kind='class'):
        name = name or bid
        if kind == 'ref':
            h = REF_H
        else:
            h = (HDR_S if stereo else HDR)
            h += (PAD + len(fields) * LH) if fields else EMPTY
            h += (PAD + len(methods) * LH) if methods else EMPTY
        self.boxes[bid] = dict(x=x, y=y, w=w, h=h, name=name, stereo=stereo,
                               fields=list(fields), methods=list(methods), kind=kind)
        return self.boxes[bid]

    def ref(self, bid, x, y, w, page, name=None):
        return self.cls(bid, x, y, w, name=name or bid.split('#')[0], stereo=f'<<ref: Page {page}>>', kind='ref')

    def note(self, x, y, w, lines, title=None, color='#fffbe8', border='#d9c36a'):
        self.notes.append((x, y, w, lines, title, color, border))

    def bottom(self, bid):
        b = self.boxes[bid]
        return b['y'] + b['h']

    # ---------- anchors ----------
    def P(self, bid, side, t=0.5):
        b = self.boxes[bid]
        x, y, w, h = b['x'], b['y'], b['w'], b['h']
        if side == 't': return (x + w * t, y)
        if side == 'b': return (x + w * t, y + h)
        if side == 'l': return (x, y + h * t)
        if side == 'r': return (x + w, y + h * t)
        raise ValueError(side)

    def edge(self, kind, pts, label=None, lpos=None, m1=None, m2=None, m1s=1, m2s=1):
        self.edges.append(dict(kind=kind, pts=[tuple(p) for p in pts], label=label, lpos=lpos,
                               m1=m1, m2=m2, m1s=m1s, m2s=m2s))

    # ---------- rendering ----------
    def render_box(self, b):
        border, hbg = KIND_STYLE[b['kind']]
        x, y, w, h = b['x'], b['y'], b['w'], b['h']
        if b['kind'] == 'ref':
            return (f'<div class="box ref" style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;'
                    f'border-color:{border};background:{hbg}">'
                    f'<div class="rst">{esc(b["stereo"])}</div><div class="rname">{esc(b["name"])}</div></div>')
        out = [f'<div class="box" style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;border-color:{border}">']
        hh = HDR_S if b['stereo'] else HDR
        name_cls = 'name it' if b['kind'] == 'abstract' else 'name'
        out.append(f'<div class="hdr" style="height:{hh}px;background:{hbg};border-color:{border}">')
        if b['stereo']:
            out.append(f'<div class="st">{esc(b["stereo"])}</div>')
        out.append(f'<div class="{name_cls}">{esc(b["name"])}</div></div>')
        for part, last in ((b['fields'], False), (b['methods'], True)):
            ph = (PAD + len(part) * LH) if part else EMPTY
            style = f'height:{ph}px;border-color:{border}' + (';border-bottom:none' if last else '')
            out.append(f'<div class="cmp" style="{style}">')
            for m in part:
                cls = 'ln'
                if m.startswith('_'):
                    cls += ' ul'; m = m[1:]
                if m.startswith('/'):
                    cls += ' it'; m = m[1:]
                out.append(f'<div class="{cls}">{esc(m)}</div>')
            out.append('</div>')
        out.append('</div>')
        return ''.join(out)

    def render_edges(self):
        s = []
        for e in self.edges:
            k = e['kind']
            dash = ' stroke-dasharray="5,3"' if k in ('realize', 'depend', 'dline') else ''
            ms = me = ''
            if k in ('inherit', 'realize'): me = 'url(#tri)'
            elif k in ('assoc', 'depend'): me = 'url(#arr)'
            elif k == 'compose': ms, me = 'url(#dfill)', 'url(#arr)'
            elif k == 'aggregate': ms, me = 'url(#dhol)', 'url(#arr)'
            elif k == 'line': pass
            d = ' '.join(f'{"M" if i == 0 else "L"}{x:.1f},{y:.1f}' for i, (x, y) in enumerate(e['pts']))
            attrs = (f' marker-start="{ms}"' if ms else '') + (f' marker-end="{me}"' if me else '')
            s.append(f'<path d="{d}" fill="none" stroke="#3a3f47" stroke-width="1.2"{dash}{attrs}/>')
            if e['label']:
                if e['lpos']:
                    lx, ly, anc = e['lpos'][0], e['lpos'][1], 'middle'
                else:
                    lx, ly, anc = self._mid_label(e['pts'])
                s.append(f'<text x="{lx:.1f}" y="{ly:.1f}" class="lbl" text-anchor="{anc}">{esc(e["label"])}</text>')
            for key, side, at_start in (('m1', e['m1s'], True), ('m2', e['m2s'], False)):
                if e[key]:
                    mx, my = self._mult_pos(e['pts'], at_start, side)
                    s.append(f'<text x="{mx:.1f}" y="{my:.1f}" class="mult" text-anchor="middle">{esc(e[key])}</text>')
        return ''.join(s)

    @staticmethod
    def _mid_label(pts):
        best, seg = -1, None
        for a, b in zip(pts, pts[1:]):
            L = abs(a[0] - b[0]) + abs(a[1] - b[1])
            if L > best: best, seg = L, (a, b)
        (x1, y1), (x2, y2) = seg
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
        if abs(x1 - x2) < 1:          # vertical segment: label to the right
            return mx + 7, my + 3, 'start'
        return mx, my - 5, 'middle'

    @staticmethod
    def _mult_pos(pts, at_start, side):
        p, q = (pts[0], pts[1]) if at_start else (pts[-1], pts[-2])
        dx, dy = q[0] - p[0], q[1] - p[1]
        n = max(abs(dx) + abs(dy), 1e-6)
        dx, dy = dx / n, dy / n
        px, py = -dy * side, dx * side
        along = 11 if at_start else 15
        return p[0] + dx * along + px * 8, p[1] + dy * along + py * 8 + 3

    def render(self):
        g = []
        for (x, y, w, h, title, color) in self.groups:
            bg, bd, tab = GROUP_STYLE[color]
            g.append(f'<div class="grp" style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;background:{bg};border-color:{bd}"></div>')
            g.append(f'<div class="tab" style="left:{x}px;top:{y - 15}px;background:{tab};border-color:{bd}">{esc(title)}</div>')
        notes = []
        for (x, y, w, lines, title, color, border) in self.notes:
            inner = (f'<div class="ntitle">{esc(title)}</div>' if title else '') + ''.join(
                f'<div class="nl">{esc(l)}</div>' for l in lines)
            notes.append(f'<div class="note" style="left:{x}px;top:{y}px;width:{w}px;background:{color};border-color:{border}">{inner}</div>')
        boxes = ''.join(self.render_box(b) for b in self.boxes.values())
        return f'''<section class="page">
<div class="title">Non-Profit Organization Management System — UML Class Diagram</div>
<div class="sub">Page {self.number} of {self.total}: {esc(self.subtitle)} &nbsp;|&nbsp; Covers {esc(self.covers)}</div>
<div class="badge">CSE336 — Final Version</div><div class="rule"></div>
{''.join(g)}
<svg class="edges" width="{W}" height="{H}" viewBox="0 0 {W} {H}">{DEFS}{self.render_edges()}</svg>
{boxes}{''.join(notes)}
{LEGEND}
</section>'''


DEFS = '''<defs>
<marker id="tri" markerUnits="userSpaceOnUse" markerWidth="14" markerHeight="14" refX="12" refY="6" orient="auto"><path d="M0,0 L12,6 L0,12 z" fill="#fff" stroke="#3a3f47" stroke-width="1.2"/></marker>
<marker id="arr" markerUnits="userSpaceOnUse" markerWidth="12" markerHeight="12" refX="10" refY="5" orient="auto"><path d="M0,0 L10,5 L0,10" fill="none" stroke="#3a3f47" stroke-width="1.2"/></marker>
<marker id="dfill" markerUnits="userSpaceOnUse" markerWidth="16" markerHeight="12" refX="1" refY="5" orient="auto"><path d="M1,5 L7,1 L13,5 L7,9 z" fill="#3a3f47" stroke="#3a3f47" stroke-width="1"/></marker>
<marker id="dhol" markerUnits="userSpaceOnUse" markerWidth="16" markerHeight="12" refX="1" refY="5" orient="auto"><path d="M1,5 L7,1 L13,5 L7,9 z" fill="#fff" stroke="#3a3f47" stroke-width="1"/></marker>
</defs>'''

LEGEND = '''<div class="legend"><b>UML Legend:</b>
<svg width="680" height="16" viewBox="0 0 680 16">''' + DEFS + '''
<path d="M2,8 L34,8" stroke="#3a3f47" stroke-width="1.2" marker-end="url(#tri)"/><text x="40" y="11" class="lg">Inheritance</text>
<path d="M98,8 L130,8" stroke="#3a3f47" stroke-width="1.2" stroke-dasharray="5,3" marker-end="url(#tri)"/><text x="136" y="11" class="lg">Realization</text>
<path d="M194,8 L226,8" stroke="#3a3f47" stroke-width="1.2" marker-start="url(#dfill)"/><text x="232" y="11" class="lg">Composition</text>
<path d="M296,8 L328,8" stroke="#3a3f47" stroke-width="1.2" marker-start="url(#dhol)"/><text x="334" y="11" class="lg">Aggregation</text>
<path d="M398,8 L430,8" stroke="#3a3f47" stroke-width="1.2" marker-end="url(#arr)"/><text x="436" y="11" class="lg">Association</text>
<path d="M498,8 L530,8" stroke="#3a3f47" stroke-width="1.2" stroke-dasharray="5,3" marker-end="url(#arr)"/><text x="536" y="11" class="lg">Dependency</text>
<rect x="594" y="2" width="16" height="12" fill="#f3f4f7" stroke="#8a93a3" stroke-dasharray="3,2"/><text x="616" y="11" class="lg">Cross-Page Ref</text>
</svg><span class="vis">Visibility: + public &nbsp;- private &nbsp;# protected &nbsp;<u>underlined</u> = static</span></div>'''

CSS = f'''
@page {{ size: {W}px {H}px; margin: 0; }}
* {{ box-sizing: border-box; }}
body {{ margin: 0; font-family: "Helvetica Neue", Helvetica, Arial, sans-serif; color: #1d2330; }}
.page {{ position: relative; width: {W}px; height: {H}px; overflow: hidden; page-break-after: always; background: #fff; }}
.title {{ position: absolute; left: 30px; top: 18px; font-size: 19px; font-weight: 700; }}
.sub {{ position: absolute; left: 30px; top: 44px; font-size: 10px; color: #4a5263; }}
.badge {{ position: absolute; right: 30px; top: 20px; background: #1d2330; color: #fff; font-weight: 700; font-size: 10.5px; padding: 6px 10px; border-radius: 4px; }}
.rule {{ position: absolute; left: 30px; right: 30px; top: 64px; border-top: 1.5px solid #1d2330; }}
.grp {{ position: absolute; border: 1.2px solid; border-radius: 3px; }}
.tab {{ position: absolute; height: 15px; padding: 1px 8px; font-size: 8.6px; font-weight: 700; border: 1px solid; border-bottom: none; border-radius: 3px 3px 0 0; white-space: nowrap; }}
.edges {{ position: absolute; left: 0; top: 0; }}
.box {{ position: absolute; border: 1.3px solid; border-radius: 2px; background: #fff; overflow: hidden; box-shadow: 1px 1px 0 rgba(0,0,0,.06); }}
.hdr {{ border-bottom: 1.2px solid; text-align: center; display: flex; flex-direction: column; justify-content: center; }}
.st {{ font-size: 7.6px; color: #4a5263; line-height: 9px; }}
.name {{ font-size: 10px; font-weight: 700; line-height: 13px; }}
.it {{ font-style: italic; }}
.ul {{ text-decoration: underline; }}
.cmp {{ border-bottom: 1.2px solid; padding: 3px 6px; }}
.ln {{ font-size: {FS}px; line-height: {LH}px; white-space: nowrap; overflow: hidden; }}
.ref {{ border-style: dashed; text-align: center; display: flex; flex-direction: column; justify-content: center; }}
.rst {{ font-size: 7.6px; font-style: italic; color: #5a6275; }}
.rname {{ font-size: 10px; font-weight: 700; }}
.lbl {{ font-size: 8px; font-style: italic; fill: #3a3f47; }}
.mult {{ font-size: 8px; fill: #1d2330; }}
.lg {{ font-size: 8.3px; fill: #1d2330; }}
.note {{ position: absolute; border: 1px solid; padding: 4px 7px; border-radius: 2px; }}
.ntitle {{ font-size: 8.6px; font-weight: 700; margin-bottom: 2px; }}
.nl {{ font-size: 8.1px; line-height: 10.2px; white-space: nowrap; }}
.legend {{ position: absolute; left: 30px; right: 30px; top: 752px; height: 24px; border: 1px solid #c6ccd6; border-radius: 3px; background: #f7f8fa; display: flex; align-items: center; gap: 8px; padding: 0 10px; font-size: 8.6px; }}
.legend b {{ white-space: nowrap; }}
.vis {{ margin-left: auto; white-space: nowrap; font-size: 8.3px; color: #4a5263; }}
'''

CHECK_JS = '''<script>
window.addEventListener('load', () => {
  const bad = [];
  document.querySelectorAll('.ln, .name, .rname, .nl').forEach(el => {
    if (el.scrollWidth > el.clientWidth + 1) bad.push(el.textContent);
  });
  document.querySelectorAll('.page').forEach((p, i) => {
    p.querySelectorAll('.box, .note').forEach(b => {
      const r = b.getBoundingClientRect(), pr = p.getBoundingClientRect();
      if (r.bottom - pr.top > 750) bad.push('page ' + (i + 1) + ' too low: ' + b.textContent.slice(0, 40));
    });
  });
  const d = document.createElement('pre'); d.id = 'overflow-report'; d.textContent = 'OVERFLOW:' + JSON.stringify(bad);
  d.style.display = 'none'; document.body.appendChild(d);
});
</script>'''


def document(pages):
    return ('<!doctype html><html><head><meta charset="utf-8"><style>' + CSS + '</style></head><body>'
            + ''.join(p.render() for p in pages) + CHECK_JS + '</body></html>')
