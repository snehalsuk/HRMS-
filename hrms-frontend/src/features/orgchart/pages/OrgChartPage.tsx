import { useMemo, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Search } from 'lucide-react'
import { Card } from '../../../components/Card'
import { Input } from '../../../components/Input'
import { Spinner } from '../../../components/Spinner'
import { employeeApi } from '../../employees/api/employeeApi'
import { buildOrgTree, findAncestorIdsMatching } from '../components/buildTree'
import { OrgTreeNodeView } from '../components/OrgTreeNodeView'

export function OrgChartPage() {
  const [search, setSearch] = useState('')
  const { data: employees, isLoading } = useQuery({ queryKey: ['employees', 'org-chart'], queryFn: employeeApi.orgChart })

  const tree = useMemo(() => buildOrgTree(employees ?? []), [employees])
  const forceExpandIds = useMemo(() => findAncestorIdsMatching(tree, search), [tree, search])

  return (
    <div className="space-y-4">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Org Chart</h1>
        <div className="relative w-full sm:w-72">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
          <Input
            placeholder="Find someone…"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
      </div>

      <Card>
        {isLoading ? (
          <Spinner />
        ) : tree.length === 0 ? (
          <p className="text-sm text-gray-500 dark:text-gray-400">No employees found.</p>
        ) : (
          <div className="space-y-1">
            {tree.map((root) => (
              <OrgTreeNodeView key={root.employee.id} node={root} searchQuery={search} forceExpandIds={forceExpandIds} />
            ))}
          </div>
        )}
      </Card>
    </div>
  )
}
