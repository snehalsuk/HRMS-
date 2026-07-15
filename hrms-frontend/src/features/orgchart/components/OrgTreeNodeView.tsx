import { useState } from 'react'
import { ChevronDown, ChevronRight } from 'lucide-react'
import clsx from 'clsx'
import type { OrgTreeNode } from './buildTree'

function initials(name: string) {
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join('')
}

interface OrgTreeNodeViewProps {
  node: OrgTreeNode
  searchQuery: string
  forceExpandIds: Set<number>
}

export function OrgTreeNodeView({ node, searchQuery, forceExpandIds }: OrgTreeNodeViewProps) {
  const [manuallyToggled, setManuallyToggled] = useState<boolean | null>(null)
  const hasChildren = node.children.length > 0
  const shouldForceExpand = forceExpandIds.has(node.employee.id)
  const expanded = manuallyToggled ?? (searchQuery ? shouldForceExpand : true)

  const isMatch =
    searchQuery.trim().length > 0 && node.employee.fullName.toLowerCase().includes(searchQuery.trim().toLowerCase())

  return (
    <div className="relative">
      <div
        className={clsx(
          'flex items-center gap-2 rounded-md px-2 py-1.5 transition-colors',
          isMatch ? 'bg-yellow-100 dark:bg-yellow-900/30' : 'hover:bg-gray-50 dark:hover:bg-gray-800/60',
        )}
      >
        <button
          onClick={() => setManuallyToggled(!expanded)}
          className={clsx('flex h-5 w-5 flex-shrink-0 items-center justify-center rounded text-gray-400', !hasChildren && 'invisible')}
          aria-label={expanded ? 'Collapse' : 'Expand'}
        >
          {expanded ? <ChevronDown className="h-4 w-4" /> : <ChevronRight className="h-4 w-4" />}
        </button>

        <div className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-full bg-brand-100 text-xs font-semibold text-brand-700 dark:bg-brand-900/40 dark:text-brand-300">
          {initials(node.employee.fullName)}
        </div>

        <div className="min-w-0">
          <p className="truncate text-sm font-medium text-gray-900 dark:text-gray-100">{node.employee.fullName}</p>
          <p className="truncate text-xs text-gray-500 dark:text-gray-400">
            {node.employee.designation ?? 'No designation'}
            {node.employee.departmentName ? ` · ${node.employee.departmentName}` : ''}
          </p>
        </div>
      </div>

      {expanded && hasChildren && (
        <div className="ml-6 border-l border-gray-200 pl-4 dark:border-gray-800">
          {node.children.map((child) => (
            <OrgTreeNodeView key={child.employee.id} node={child} searchQuery={searchQuery} forceExpandIds={forceExpandIds} />
          ))}
        </div>
      )}
    </div>
  )
}
