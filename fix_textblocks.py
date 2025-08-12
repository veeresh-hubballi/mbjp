#!/usr/bin/env python3
import re
import os
import glob

def fix_text_blocks_in_file(file_path):
    """Fix text blocks in a Java file by converting them to string concatenation"""
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Pattern to match text blocks
    pattern = r'(\s*)([a-zA-Z_][a-zA-Z0-9_]*\s*=\s*)"""(.*?)""";'
    
    def replace_text_block(match):
        indent = match.group(1)
        assignment = match.group(2)
        text_content = match.group(3)
        
        # Split into lines and process each
        lines = text_content.split('\n')
        java_lines = []
        
        for i, line in enumerate(lines):
            # Remove leading whitespace that matches the original indentation
            clean_line = line.strip()
            if not clean_line and i == 0:
                continue  # Skip initial empty line
            if not clean_line and i == len(lines) - 1:
                continue  # Skip final empty line
                
            # Escape quotes and backslashes
            escaped_line = clean_line.replace('\\', '\\\\').replace('"', '\\"')
            
            if i == 0 or (i == 1 and not lines[0].strip()):
                java_lines.append(f'"{escaped_line}\\n"')
            else:
                java_lines.append(f'            "{escaped_line}\\n"')
        
        if java_lines:
            # Remove the last \n from the final line
            java_lines[-1] = java_lines[-1].replace('\\n"', '"')
            result = indent + assignment + java_lines[0]
            if len(java_lines) > 1:
                result += ' +\n' + ' +\n'.join(java_lines[1:])
            result += ';'
            return result
        else:
            return indent + assignment + '"";'
    
    # Apply the replacement
    fixed_content = re.sub(pattern, replace_text_block, content, flags=re.DOTALL)
    
    if fixed_content != content:
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(fixed_content)
        print(f"Fixed text blocks in {file_path}")
        return True
    return False

# Find all Java files with text blocks
java_files = glob.glob('/Users/veereshhubballi/Desktop/codes/cluade/src/main/java/com/migration/java8/**/*.java', recursive=True)

for file_path in java_files:
    with open(file_path, 'r', encoding='utf-8') as f:
        if '"""' in f.read():
            fix_text_blocks_in_file(file_path)