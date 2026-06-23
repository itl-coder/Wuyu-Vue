/** 树操作工具 */
/** 平铺列表转树 */
export function listToTree(list) {
    const map = new Map();
    const roots = [];
    list.forEach((item) => {
        map.set(item.id, { ...item, children: [] });
    });
    list.forEach((item) => {
        const node = map.get(item.id);
        if (item.parentId === 0) {
            roots.push(node);
        }
        else {
            const parent = map.get(item.parentId);
            if (parent) {
                parent.children = parent.children || [];
                parent.children.push(node);
            }
        }
    });
    return roots;
}
